package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.api.client.MhApiClient;
import com.gestorarmadurasmh.api.dto.ArmorDto;
import com.gestorarmadurasmh.api.dto.ArmorSetDto;
import com.gestorarmadurasmh.api.dto.CharmDto;
import com.gestorarmadurasmh.api.dto.ItemDto;
import com.gestorarmadurasmh.api.dto.SkillDto;
import com.gestorarmadurasmh.domain.enums.Language;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Orquesta la sincronización completa respetando el orden de dependencias.
 */
public class SyncCoordinator {

    private final MhApiClient client;
    private final SyncDao dao;
    private final boolean force;

    /**
     * Crea un coordinador que omite los pasos ya sincronizados con la versión actual.
     *
     * @param client cliente de la API
     * @param dao    DAO de sincronización
     */
    public SyncCoordinator(MhApiClient client, SyncDao dao) {
        this(client, dao, false);
    }

    /**
     * Crea un coordinador con control sobre la omisión de pasos actualizados.
     *
     * @param client cliente de la API
     * @param dao    DAO de sincronización
     * @param force  {@code true} para reimportar aunque la versión coincida
     */
    public SyncCoordinator(MhApiClient client, SyncDao dao, boolean force) {
        if (client == null) {
            throw new IllegalArgumentException("client no puede ser null");
        }
        if (dao == null) {
            throw new IllegalArgumentException("dao no puede ser null");
        }
        this.client = client;
        this.dao = dao;
        this.force = force;
    }

    /**
     * Ejecuta la sincronización en orden y detiene el proceso ante el primer fallo.
     *
     * @return informe con los pasos procesados, omitidos y fallidos
     */
    public SyncReport sync() {
        String sourceVersion = client.fetchVersion();
        List<Endpoint> processed = new ArrayList<>();
        List<Endpoint> skipped = new ArrayList<>();
        Map<Endpoint, String> errors = new LinkedHashMap<>();

        for (Endpoint endpoint : Endpoint.importOrder()) {
            if (!force && dao.isUpToDate(endpoint, sourceVersion)) {
                skipped.add(endpoint);
                continue;
            }
            try {
                syncEndpoint(endpoint, sourceVersion);
                processed.add(endpoint);
            } catch (RuntimeException e) {
                errors.put(endpoint, describe(e));
                break;
            }
        }
        return new SyncReport(sourceVersion, processed, skipped, errors);
    }

    private void syncEndpoint(Endpoint endpoint, String sourceVersion) {
        switch (endpoint) {
            case SKILLS -> sync(endpoint, sourceVersion, SkillDto.class, new SkillImporter());
            case ITEMS -> sync(endpoint, sourceVersion, ItemDto.class, new ItemImporter());
            case ARMOR_SETS -> sync(endpoint, sourceVersion, ArmorSetDto.class, new ArmorSetImporter());
            case ARMOR -> sync(endpoint, sourceVersion, ArmorDto.class, new ArmorPieceImporter());
            case CHARMS -> sync(endpoint, sourceVersion, CharmDto.class, new CharmImporter());
            case ARMOR_SETS_BONUS ->
                    sync(endpoint, sourceVersion, ArmorSetDto.class, new BonusImporter());
        }
    }

    private <T> void sync(Endpoint endpoint, String sourceVersion, Class<T> dtoType,
                          SyncImporter<T> importer) {
        try {
            if (importer.endpoint() != endpoint) {
                throw new SyncException("El importador " + importer.endpoint()
                        + " no coincide con el paso " + endpoint);
            }
            for (Language language : Language.values()) {
                dao.markRunning(endpoint, language, sourceVersion);
            }
            List<T> en = client.fetchAll(endpoint.apiPath(), Language.EN, dtoType);
            List<T> es = client.fetchAll(endpoint.apiPath(), Language.ES, dtoType);
            dao.runInTransaction(() -> {
                importer.importAll(en, es, dao);
                String message = "importados " + en.size() + " elementos";
                for (Language language : Language.values()) {
                    dao.markSuccess(endpoint, language, sourceVersion, message);
                }
            });
        } catch (RuntimeException | Error e) {
            markFailedSafely(endpoint, sourceVersion, describe(e), e);
            throw e;
        }
    }

    private void markFailedSafely(Endpoint endpoint, String sourceVersion, String message,
                                  Throwable original) {
        for (Language language : Language.values()) {
            try {
                dao.markFailed(endpoint, language, sourceVersion, message);
            } catch (RuntimeException metadataError) {
                original.addSuppressed(metadataError);
            }
        }
    }

    private String describe(Throwable error) {
        String message = error.getMessage();
        return message == null || message.isBlank()
                ? error.getClass().getSimpleName()
                : message;
    }
}
