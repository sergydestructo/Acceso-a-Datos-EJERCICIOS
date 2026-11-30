package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.dto.SyncResult;

/**
 * Vista del panel de sincronización.
 */
public interface SyncView {

    /**
     * Añade una línea al registro de actividad.
     *
     * @param line línea a añadir
     */
    void appendLine(String line);

    /**
     * Activa o desactiva el estado de ejecución.
     *
     * @param running {@code true} mientras la sincronización está en curso
     */
    void setRunning(boolean running);

    /**
     * Muestra el informe final de sincronización.
     *
     * @param result resultado obtenido
     */
    void showResult(SyncResult result);

    /**
     * Muestra un mensaje de error al usuario.
     *
     * @param message mensaje legible
     */
    void showError(String message);
}
