package com.gestorarmadurasmh.api.client;

/**
 * Excepción unchecked que aísla los errores de comunicación con la API externa.
 */
public class ApiClientException extends RuntimeException {

    /**
     * Crea una excepción con un mensaje descriptivo.
     *
     * @param message mensaje que explica el fallo producido
     */
    public ApiClientException(String message) {
        super(message);
    }

    /**
     * Crea una excepción con un mensaje descriptivo y su causa original.
     *
     * @param message mensaje que explica el fallo producido
     * @param cause   excepción original
     */
    public ApiClientException(String message, Throwable cause) {
        super(message, cause);
    }
}
