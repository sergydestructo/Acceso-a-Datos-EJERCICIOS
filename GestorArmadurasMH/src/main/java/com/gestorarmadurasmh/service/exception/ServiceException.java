package com.gestorarmadurasmh.service.exception;

/**
 * Excepción de la capa de servicio con mensaje apto para interfaz de usuario.
 */
public class ServiceException extends RuntimeException {

    private final String userMessage;

    public ServiceException(String userMessage, String technicalMessage, Throwable cause) {
        super(technicalMessage, cause);
        this.userMessage = userMessage;
    }

    public ServiceException(String userMessage, Throwable cause) {
        super(cause);
        this.userMessage = userMessage;
    }

    public String getUserMessage() {
        return userMessage;
    }
}
