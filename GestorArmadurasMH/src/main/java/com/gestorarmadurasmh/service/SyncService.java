package com.gestorarmadurasmh.service;

import com.gestorarmadurasmh.service.dto.SyncResult;

/**
 * Caso de uso de sincronización de datos desde la API.
 */
public interface SyncService {

    /**
     * Ejecuta la sincronización completa.
     *
     * @param force reimporta aunque la versión ya esté actualizada
     * @return resultado orientado a UI
     */
    SyncResult synchronize(boolean force);
}
