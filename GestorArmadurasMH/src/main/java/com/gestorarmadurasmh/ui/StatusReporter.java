package com.gestorarmadurasmh.ui;

/**
 * Salida de mensajes de estado para la barra inferior de la ventana.
 */
@FunctionalInterface
public interface StatusReporter {

    /**
     * Publica un mensaje de estado.
     *
     * @param message mensaje a mostrar
     */
    void report(String message);
}
