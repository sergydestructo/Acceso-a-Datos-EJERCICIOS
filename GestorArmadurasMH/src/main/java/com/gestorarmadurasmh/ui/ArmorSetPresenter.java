package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.ArmorCatalogService;
import com.gestorarmadurasmh.service.dto.ArmorSetSummary;
import com.gestorarmadurasmh.service.exception.ServiceException;

import java.util.List;
import java.util.Objects;

/**
 * Presenter del catálogo de conjuntos de armadura.
 */
public final class ArmorSetPresenter {

    private final ArmorSetView view;
    private final ArmorCatalogService service;
    private final StatusReporter status;

    /**
     * @param view    vista a actualizar
     * @param service servicios de consulta
     * @param status  salida de estado
     */
    public ArmorSetPresenter(ArmorSetView view, ArmorCatalogService service, StatusReporter status) {
        this.view = Objects.requireNonNull(view, "view");
        this.service = Objects.requireNonNull(service, "service");
        this.status = Objects.requireNonNull(status, "status");
    }

    /**
     * Carga el listado de conjuntos.
     */
    public void loadSets() {
        try {
            List<ArmorSetSummary> sets = service.listArmorSets();
            view.showSets(sets);
            view.clearDetail();
            status.report(sets.size() + " conjuntos cargados");
        } catch (ServiceException e) {
            UiErrors.log(e);
            view.showError(e.getUserMessage());
            status.report("No se pudieron cargar los conjuntos");
        } catch (RuntimeException e) {
            UiErrors.log(e);
            view.showError(UiErrors.messageOf(e));
            status.report("No se pudieron cargar los conjuntos");
        }
    }

    /**
     * Carga el detalle del conjunto seleccionado.
     *
     * @param armorSetId identificador del conjunto
     */
    public void selectSet(int armorSetId) {
        try {
            service.getArmorSetDetail(armorSetId).ifPresentOrElse(view::showDetail, view::clearDetail);
        } catch (ServiceException e) {
            UiErrors.log(e);
            view.showError(e.getUserMessage());
        } catch (RuntimeException e) {
            UiErrors.log(e);
            view.showError(UiErrors.messageOf(e));
        }
    }

    /**
     * Recarga el listado tras un cambio de idioma.
     */
    public void reload() {
        loadSets();
    }
}
