package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.SyncService;
import com.gestorarmadurasmh.service.dto.SyncResult;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Panel de sincronización con la API externa.
 */
public final class SyncPanel extends JPanel implements SyncView, Reloadable {

    private final JTextArea logArea = new JTextArea(12, 40);
    private final JProgressBar progressBar = new JProgressBar();
    private final JButton syncButton = new JButton("Sincronizar");
    private final JCheckBox forceCheck = new JCheckBox("Forzar reimportación");
    private final SyncPresenter presenter;

    /**
     * @param service     servicio de sincronización
     * @param status      salida de estado
     * @param onCompleted acción a ejecutar cuando termina una sincronización correcta
     */
    public SyncPanel(SyncService service, StatusReporter status, Runnable onCompleted) {
        this.presenter = new SyncPresenter(this, service, status, onCompleted);
        setLayout(new BorderLayout(8, 8));
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        syncButton.addActionListener(event -> startSync(forceCheck.isSelected()));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(syncButton);
        controls.add(forceCheck);
        controls.add(new JLabel("La sincronización descarga ambos idiomas desde la API."));
        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(progressBar, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    @Override
    public void appendLine(String line) {
        logArea.append(line + System.lineSeparator());
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    @Override
    public void setRunning(boolean running) {
        syncButton.setEnabled(!running);
        forceCheck.setEnabled(!running);
        progressBar.setVisible(running);
    }

    @Override
    public void showResult(SyncResult result) {
        appendLine("Versión de la API: " + result.sourceVersion());
        appendLine("Procesados: " + (result.processed().isEmpty() ? "—" : String.join(", ", result.processed())));
        appendLine("Omitidos: " + (result.skipped().isEmpty() ? "—" : String.join(", ", result.skipped())));
        result.errors().forEach((endpoint, error) -> appendLine("Error en " + endpoint + ": " + error));
        appendLine(result.hasErrors() ? "Finalizado con errores." : "Finalizado correctamente.");
    }

    @Override
    public void showError(String message) {
        appendLine("Error: " + message);
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Inicia una sincronización, por ejemplo desde el diálogo inicial.
     *
     * @param force {@code true} para reimportar aunque la versión esté actualizada
     */
    public void startSync(boolean force) {
        presenter.synchronize(force);
    }

    @Override
    public void reload() {
        appendLine("La sincronización no depende del idioma de la interfaz.");
    }
}
