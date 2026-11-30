package com.gestorarmadurasmh.api.client;

import com.gestorarmadurasmh.api.dto.SkillDto;
import com.gestorarmadurasmh.domain.enums.Language;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MhApiClientTest {

    private final List<String> requests = new CopyOnWriteArrayList<>();
    private HttpServer server;
    private volatile String versionBody;

    @BeforeEach
    void startServer() throws IOException {
        requests.clear();
        versionBody = read("version.json");
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::handle);
        server.setExecutor(null);
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    @DisplayName("fetchVersion obtiene la versión del servidor local")
    void fetchVersionReadsVersion() {
        assertEquals("2026-01-01T00:00:00Z", client(2).fetchVersion());
        assertEquals(List.of("/version"), requests);
    }

    @Test
    @DisplayName("fetchAll pagina con limit y offset hasta la última página corta")
    void fetchAllPaginatesUntilShortPage() {
        List<SkillDto> skills = client(2).fetchAll("skills", Language.EN, SkillDto.class);

        assertEquals(List.of(1, 2, 3, 4, 5), skills.stream().map(SkillDto::id).toList());
        assertEquals(3, requests.size());
        assertTrue(requests.get(0).startsWith("/en/skills?"), requests.get(0));
        assertTrue(requests.get(0).contains("limit=2") && requests.get(0).contains("offset=0"), requests.get(0));
        assertTrue(requests.get(1).contains("offset=2"), requests.get(1));
        assertTrue(requests.get(2).contains("offset=4"), requests.get(2));
    }

    @Test
    @DisplayName("fetchAll convierte errores HTTP en ApiClientException con el código de la API")
    void fetchAllConvertsApiError() {
        ApiClientException error = assertThrows(ApiClientException.class,
                () -> client(2).fetchAll("error", Language.ES, SkillDto.class));

        assertTrue(error.getMessage().contains("HTTP 404"), error.getMessage());
        assertTrue(error.getMessage().contains("NOT_FOUND"), error.getMessage());
    }

    @Test
    @DisplayName("fetchVersion rechaza una respuesta JSON inválida")
    void fetchVersionRejectsInvalidJson() {
        versionBody = read("invalid.json");

        ApiClientException error = assertThrows(ApiClientException.class, () -> client(2).fetchVersion());

        assertTrue(error.getMessage().contains("JSON inválida"), error.getMessage());
    }

    private MhApiClient client(int pageSize) {
        return new MhApiClient("http://127.0.0.1:" + server.getAddress().getPort(),
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build(),
                new Gson(), pageSize);
    }

    private void handle(HttpExchange exchange) throws IOException {
        URI uri = exchange.getRequestURI();
        requests.add(uri.toString());
        String path = uri.getPath();
        if (path.equals("/version")) {
            respond(exchange, 200, versionBody);
        } else if (path.endsWith("/skills")) {
            respond(exchange, 200, page(queryInt(uri, "offset", 0), queryInt(uri, "limit", 100)));
        } else if (path.endsWith("/error")) {
            respond(exchange, 404, read("error.json"));
        } else {
            respond(exchange, 404, "{}");
        }
    }

    private static String page(int offset, int limit) {
        JsonArray all = JsonParser.parseString(read("skills.json")).getAsJsonArray();
        JsonArray result = new JsonArray();
        for (int index = offset; index < Math.min(offset + limit, all.size()); index++) {
            result.add(all.get(index).deepCopy());
        }
        return result.toString();
    }

    private static int queryInt(URI uri, String name, int defaultValue) {
        String query = uri.getQuery();
        if (query == null) {
            return defaultValue;
        }
        for (String pair : query.split("&")) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue[0].equals(name)) {
                return Integer.parseInt(keyValue[1]);
            }
        }
        return defaultValue;
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static String read(String fileName) {
        try (InputStream input = MhApiClientTest.class.getResourceAsStream("/fixtures/" + fileName)) {
            if (input == null) {
                throw new IllegalStateException("Fixture no encontrada: " + fileName);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
