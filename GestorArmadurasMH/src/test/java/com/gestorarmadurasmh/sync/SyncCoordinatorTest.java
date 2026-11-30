package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.api.client.ApiClientException;
import com.gestorarmadurasmh.api.client.MhApiClient;
import com.gestorarmadurasmh.domain.enums.Language;
import com.google.gson.Gson;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.http.HttpClient;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SyncCoordinatorTest {

    @Test
    @DisplayName("sincroniza todos los pasos en orden de dependencias")
    void processesAllEndpointsInOrder() {
        SyncReport report = new SyncCoordinator(new StubApiClient("v1"), new RecordingSyncDao()).sync();

        assertEquals("v1", report.sourceVersion());
        assertEquals(Endpoint.importOrder(), report.processed());
        assertTrue(report.skipped().isEmpty());
        assertFalse(report.hasErrors());
    }

    @Test
    @DisplayName("omite los pasos ya sincronizados con la misma versión")
    void skipsUpToDateEndpoints() {
        RecordingSyncDao dao = new RecordingSyncDao();
        markAllSuccess(dao, "v1");
        StubApiClient client = new StubApiClient("v1");

        SyncReport report = new SyncCoordinator(client, dao).sync();

        assertEquals(Endpoint.importOrder(), report.skipped());
        assertTrue(report.processed().isEmpty());
        assertTrue(client.calls().isEmpty());
    }

    @Test
    @DisplayName("una versión distinta obliga a reprocesar")
    void versionMismatchReprocesses() {
        RecordingSyncDao dao = new RecordingSyncDao();
        markAllSuccess(dao, "v0");

        SyncReport report = new SyncCoordinator(new StubApiClient("v1"), dao).sync();

        assertEquals(Endpoint.importOrder(), report.processed());
        assertTrue(report.skipped().isEmpty());
    }

    @Test
    @DisplayName("force reimporta aunque la versión coincida")
    void forceReprocesses() {
        RecordingSyncDao dao = new RecordingSyncDao();
        markAllSuccess(dao, "v1");

        SyncReport report = new SyncCoordinator(new StubApiClient("v1"), dao, true).sync();

        assertEquals(Endpoint.importOrder(), report.processed());
        assertTrue(report.skipped().isEmpty());
    }

    @Test
    @DisplayName("se detiene en el primer fallo y marca el paso como failed")
    void stopsAtFirstFailure() {
        RecordingSyncDao dao = new RecordingSyncDao();
        StubApiClient client = new StubApiClient("v1");
        client.fail(Endpoint.ITEMS);

        SyncReport report = new SyncCoordinator(client, dao).sync();

        assertEquals(List.of(Endpoint.SKILLS), report.processed());
        assertEquals(Set.of(Endpoint.ITEMS), report.errors().keySet());
        assertTrue(report.errors().get(Endpoint.ITEMS).contains("fallo simulado"),
                report.errors().get(Endpoint.ITEMS));
        assertEquals(SyncStatus.FAILED,
                dao.findState(Endpoint.ITEMS, Language.ES).orElseThrow().status());
        assertEquals(SyncStatus.FAILED,
                dao.findState(Endpoint.ITEMS, Language.EN).orElseThrow().status());
        assertTrue(dao.items().isEmpty());
    }

    private static void markAllSuccess(RecordingSyncDao dao, String version) {
        for (Endpoint endpoint : Endpoint.importOrder()) {
            for (Language language : Language.values()) {
                dao.markSuccess(endpoint, language, version, "ok");
            }
        }
    }

    private static final class StubApiClient extends MhApiClient {

        private final String version;
        private final Set<String> failingPaths = new HashSet<>();
        private final List<String> calls = new ArrayList<>();

        StubApiClient(String version) {
            super("http://stub.invalid", HttpClient.newHttpClient(), new Gson(), 100);
            this.version = version;
        }

        void fail(Endpoint endpoint) {
            failingPaths.add(endpoint.apiPath());
        }

        List<String> calls() {
            return List.copyOf(calls);
        }

        @Override
        public String fetchVersion() {
            return version;
        }

        @Override
        public <T> List<T> fetchAll(String endpointPath, Language language, Class<T> dtoType) {
            calls.add(language.getCode() + "/" + endpointPath);
            if (failingPaths.contains(endpointPath)) {
                throw new ApiClientException("fallo simulado en " + endpointPath);
            }
            return List.of();
        }
    }
}
