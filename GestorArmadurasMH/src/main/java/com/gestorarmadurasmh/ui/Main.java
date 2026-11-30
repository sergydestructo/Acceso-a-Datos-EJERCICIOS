package com.gestorarmadurasmh.ui;

import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada de la aplicación Swing.
 */
public final class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    private Main() {
    }

    /**
     * Inicializa la base de datos y muestra la ventana principal.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        try {
            AppBootstrap bootstrap = new AppBootstrap(Path.of("GestorArmadurasMH.sqlite"));
            bootstrap.initializeDatabase();
            SwingUtilities.invokeLater(() -> new MainFrame(bootstrap).setVisible(true));
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "No se pudo iniciar la aplicación", e);
            JOptionPane.showMessageDialog(null, UiErrors.messageOf(e), "Error de inicio", JOptionPane.ERROR_MESSAGE);
        }
    }
}
