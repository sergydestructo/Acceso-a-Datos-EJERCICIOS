package com.gestorarmadurasmh.service.dto;

import java.util.List;
import java.util.Map;

/**
 * Resultado de sincronización orientado a la capa de servicio/UI.
 *
 * @param sourceVersion versión consultada en la API
 * @param processed     pasos procesados correctamente
 * @param skipped       pasos omitidos por estar actualizados
 * @param errors        errores por paso
 */
public record SyncResult(
        String sourceVersion,
        List<String> processed,
        List<String> skipped,
        Map<String, String> errors
) {
    public SyncResult {
        processed = List.copyOf(processed);
        skipped = List.copyOf(skipped);
        errors = Map.copyOf(errors);
    }

    /**
     * Indica si hubo errores durante la sincronización.
     *
     * @return {@code true} si existe al menos un error
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
