package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.domain.enums.Language;

/**
 * Estado persistido de un paso de sincronización para un idioma.
 *
 * @param endpoint      paso de sincronización
 * @param language      idioma del paso
 * @param status        estado actual
 * @param sourceVersion versión de la API con la que se trabajó
 * @param lastSyncAt    marca temporal ISO-8601 del último cambio de estado
 * @param message       detalle técnico del resultado
 */
public record SyncState(
        Endpoint endpoint,
        Language language,
        SyncStatus status,
        String sourceVersion,
        String lastSyncAt,
        String message
) {
}
