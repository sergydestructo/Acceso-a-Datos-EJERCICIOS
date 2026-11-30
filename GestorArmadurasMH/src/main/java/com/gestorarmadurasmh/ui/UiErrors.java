package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.exception.ServiceException;

import java.awt.Component;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JOptionPane;

/**
 * Utilidades para convertir errores de servicio en mensajes de interfaz.
 */
public final class UiErrors {

    private static final Logger LOGGER = Logger.getLogger(UiErrors.class.getName());

    private UiErrors() {
    }

    /**
     * Extrae el mensaje apto para el usuario de una cadena de excepciones.
     *
     * @param error excepción producida
     * @return mensaje legible para el usuario
     */
    public static String messageOf(Throwable error) {
        Throwable current = error;
        while (current != null && current.getCause() != null && !(current instanceof ServiceException)) {
            current = current.getCause();
        }
        if (current instanceof ServiceException serviceException) {
            return serviceException.getUserMessage();
        }
        if (current == null) {
            return "Se produjo un error inesperado.";
        }
        String detail = current.getMessage();
        return detail == null || detail.isBlank()
                ? "Se produjo un error inesperado."
                : "Se produjo un error inesperado: " + detail;
    }

    /**
     * Registra el error con su traza técnica.
     *
     * @param error excepción producida
     */
    public static void log(Throwable error) {
        LOGGER.log(Level.SEVERE, "Error en la interfaz de usuario", error);
    }

    /**
     * Muestra un error en un diálogo modal y lo registra.
     *
     * @param parent componente padre del diálogo
     * @param error  excepción producida
     */
    public static void show(Component parent, Throwable error) {
        log(error);
        JOptionPane.showMessageDialog(parent, messageOf(error), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
