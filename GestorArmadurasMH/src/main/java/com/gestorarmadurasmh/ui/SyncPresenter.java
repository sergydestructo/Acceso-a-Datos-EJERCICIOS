package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.SyncService;
import com.gestorarmadurasmh.service.dto.SyncResult;

import java.util.Objects;
import java.util.concurrent.ExecutionException;

import javax.swing.SwingWorker;

/**
 * Presenter de la sincronización con la API.
 */
public final class SyncPresenter {

    private final SyncView view;
    private final SyncService service;
    private final StatusReporter status;
    private final Runnable onCompleted;
    private SwingWorker<SyncResult, Void> worker;

    /**
     * @param view        vista a actualizar
     * @param service     servicio de sincronización
     * @param status      salida de estado
     * @param onCompleted acción a ejecutar cuando termina una sincronización correcta
     */
    public SyncPresenter(SyncView view, SyncService service, StatusReporter status, Runnable onCompleted) {
        this.view = Objects.requireNonNull(view, "view");
        this.service = Objects.requireNonNull(service, "service");
        this.status = Objects.requireNonNull(status, "status");
        this.onCompleted = Objects.requireNonNull(onCompleted, "onCompleted");
    }

    /**
     * Inicia una sincronización en segundo plano si no hay otra en curso.
     *
     * @param force {@code true} para reimportar aunque la versión esté actualizada
     */
    public void synchronize(boolean force) {
        if (worker != null && worker.getState() != SwingWorker.StateValue.DONE) {
            return;
        }
        view.setRunning(true);
        view.appendLine(force ? "Sincronización forzada iniciada..." : "Sincronización iniciada...");
        status.report("Sincronizando con la API...");
        worker = new SwingWorker<>() {
            @Override
            protected SyncResult doInBackground() {
                return service.synchronize(force);
            }

            @Override
            protected void done() {
                try {
                    SyncResult result = get();
                    view.showResult(result);
                    status.report(result.hasErrors()
                            ? "Sincronización completada con errores"
                            : "Sincronización completada");
                    onCompleted.run();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    UiErrors.log(e);
                    view.showError("Sincronización interrumpida.");
                    status.report("Sincronización interrumpida");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    UiErrors.log(cause);
                    view.showError(UiErrors.messageOf(cause));
                    status.report("Sincronización fallida");
                } finally {
                    worker = null;
                    view.setRunning(false);
                }
            }
        };
        worker.execute();
    }
}
