package com.gestorarmadurasmh.sync;

/**
 * Excepción unchecked que agrupa fallos de validación u orquestación de la sincronización.
 */
public class SyncException extends RuntimeException {

    /**
     * Crea una excepción con un mensaje descriptivo.
     *
     * @param message mensaje que explica el fallo
     */
    public SyncException(String message) {
        super(message);
    }

    /**
     * Crea una excepción con un mensaje descriptivo y su causa original.
     *
     * @param message mensaje que explica el fallo
     * @param cause   excepción original
     */
    public SyncException(String message, Throwable cause) {
        super(message, cause);
    }
}
