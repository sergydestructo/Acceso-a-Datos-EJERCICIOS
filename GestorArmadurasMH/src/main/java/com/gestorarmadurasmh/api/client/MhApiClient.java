package com.gestorarmadurasmh.api.client;

import com.gestorarmadurasmh.api.dto.ApiErrorDto;
import com.gestorarmadurasmh.api.dto.VersionDto;
import com.gestorarmadurasmh.domain.enums.Language;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Cliente HTTP para la API de Monster Hunter Wilds.
 *
 * <p>La API usa el idioma como primer segmento de la ruta y pagina los listados
 * mediante los parámetros {@code limit} y {@code offset}. Esta clase solo obtiene
 * y deserializa datos; no contiene lógica de persistencia ni de sincronización.</p>
 */
public class MhApiClient {

    private static final String DEFAULT_BASE_URL = "https://wilds.mhdb.io";
    private static final int DEFAULT_PAGE_SIZE = 100;
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

    private final String baseUrl;
    private final HttpClient httpClient;
    private final Gson gson;
    private final int pageSize;

    /**
     * Crea un cliente con la configuración por defecto.
     */
    public MhApiClient() {
        this(DEFAULT_BASE_URL, HttpClient.newBuilder().connectTimeout(DEFAULT_TIMEOUT).build(),
                new Gson(), DEFAULT_PAGE_SIZE);
    }

    /**
     * Crea un cliente con dependencias explícitas, útil para pruebas con fixtures locales.
     *
     * @param baseUrl    URL base de la API, sin barra final
     * @param httpClient cliente HTTP configurado
     * @param gson       deserializador JSON
     * @param pageSize   número de elementos solicitados por página
     */
    public MhApiClient(String baseUrl, HttpClient httpClient, Gson gson, int pageSize) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("baseUrl no puede estar vacía");
        }
        if (httpClient == null) {
            throw new IllegalArgumentException("httpClient no puede ser null");
        }
        if (gson == null) {
            throw new IllegalArgumentException("gson no puede ser null");
        }
        if (pageSize <= 0) {
            throw new IllegalArgumentException("pageSize debe ser mayor que 0");
        }
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = httpClient;
        this.gson = gson;
        this.pageSize = pageSize;
    }

    /**
     * Obtiene la versión actual de los datos de la API.
     *
     * @return marca temporal de la última actualización
     */
    public String fetchVersion() {
        JsonElement root = requestJson("/version", null, List.of());
        try {
            VersionDto version = gson.fromJson(root, VersionDto.class);
            if (version == null || version.version() == null || version.version().isBlank()) {
                throw new ApiClientException("La respuesta /version no incluye una versión válida");
            }
            return version.version();
        } catch (JsonParseException e) {
            throw new ApiClientException("No se pudo interpretar la respuesta /version", e);
        }
    }

    /**
     * Obtiene todos los elementos de un endpoint paginado.
     *
     * @param endpointPath ruta relativa del endpoint, por ejemplo {@code armor/sets}
     * @param language     idioma de los textos localizados
     * @param dtoType      tipo de registro al que se deserializa cada elemento
     * @param <T>          tipo de elemento devuelto
     * @return lista inmutable con todos los elementos
     */
    public <T> List<T> fetchAll(String endpointPath, Language language, Class<T> dtoType) {
        if (endpointPath == null || endpointPath.isBlank()) {
            throw new IllegalArgumentException("endpointPath no puede estar vacío");
        }
        if (language == null) {
            throw new IllegalArgumentException("language no puede ser null");
        }
        if (dtoType == null) {
            throw new IllegalArgumentException("dtoType no puede ser null");
        }
        String path = normalizePath(endpointPath);
        List<T> elements = new ArrayList<>();
        int offset = 0;
        while (true) {
            List<T> page = fetchPage(path, language, dtoType, offset);
            if (page.isEmpty()) {
                break;
            }
            elements.addAll(page);
            if (page.size() < pageSize) {
                break;
            }
            offset += page.size();
        }
        return List.copyOf(elements);
    }

    private <T> List<T> fetchPage(String path, Language language, Class<T> dtoType, int offset) {
        List<String> query = List.of("limit=" + pageSize, "offset=" + offset);
        JsonElement root = requestJson(path, language, query);
        if (!root.isJsonArray()) {
            throw new ApiClientException("Se esperaba un array en " + describe(path, language));
        }
        try {
            List<T> page = gson.fromJson(root, TypeToken.getParameterized(List.class, dtoType).getType());
            return page == null ? List.of() : page;
        } catch (JsonParseException | IllegalStateException e) {
            throw new ApiClientException("No se pudo interpretar la respuesta de " + describe(path, language), e);
        }
    }

    private JsonElement requestJson(String path, Language language, List<String> query) {
        URI uri = URI.create(buildUrl(path, language, query));
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(DEFAULT_TIMEOUT)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ApiClientException("Error de red al consultar " + describe(path, language), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiClientException("Consulta interrumpida: " + describe(path, language), e);
        }

        int status = response.statusCode();
        String body = response.body();
        if (status < 200 || status >= 300) {
            throw new ApiClientException(errorMessage(path, language, status, body));
        }
        if (body == null || body.isBlank()) {
            throw new ApiClientException("Respuesta vacía de " + describe(path, language));
        }
        try {
            return JsonParser.parseString(body);
        } catch (JsonParseException e) {
            throw new ApiClientException("Respuesta JSON inválida de " + describe(path, language), e);
        }
    }

    private String buildUrl(String path, Language language, List<String> query) {
        StringBuilder url = new StringBuilder(baseUrl).append('/');
        if (language != null) {
            url.append(language.getCode()).append('/');
        }
        url.append(normalizePath(path));
        if (!query.isEmpty()) {
            url.append('?').append(String.join("&", query));
        }
        return url.toString();
    }

    private String normalizePath(String path) {
        String normalized = path.trim();
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("endpointPath no puede estar vacío");
        }
        return normalized;
    }

    private String describe(String path, Language language) {
        return language == null ? normalizePath(path) : language.getCode() + "/" + normalizePath(path);
    }

    private String errorMessage(String path, Language language, int status, String body) {
        String code = null;
        String message = "cuerpo de error no interpretable";
        try {
            if (body != null && !body.isBlank()) {
                ApiErrorDto error = gson.fromJson(body, ApiErrorDto.class);
                if (error != null && error.error() != null) {
                    code = error.error().code();
                    message = error.error().message();
                }
            }
        } catch (JsonParseException e) {
            message = "cuerpo de error no interpretable";
        }
        String detail = code == null ? message : code + ": " + message;
        return "Error API " + describe(path, language) + " HTTP " + status + " - " + detail;
    }
}
