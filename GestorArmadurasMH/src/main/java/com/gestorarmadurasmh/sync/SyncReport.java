package com.gestorarmadurasmh.sync;

import java.util.List;
import java.util.Map;

/**
 * Resumen inmutable del resultado de una sincronización completa.
 *
 * @param sourceVersion versión de la API consultada
 * @param processed     pasos que terminaron correctamente
 * @param skipped       pasos ya actualizados con esa versión
 * @param errors        mensajes de error por paso fallido
 */
public record SyncReport(
        String sourceVersion,
        List<Endpoint> processed,
        List<Endpoint> skipped,
        Map<Endpoint, String> errors
) {

    /**
     * Crea una copia inmutable de las colecciones del informe.
     */
    public SyncReport {
        processed = List.copyOf(processed);
        skipped = List.copyOf(skipped);
        errors = Map.copyOf(errors);
    }

    /**
     * Indica si algún paso terminó con error.
     *
     * @return {@code true} si hay errores registrados
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
