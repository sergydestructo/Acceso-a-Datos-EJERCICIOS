package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.CharmCatalogService;
import com.gestorarmadurasmh.service.ReferenceDataService;
import com.gestorarmadurasmh.service.dto.NamedOption;
import com.gestorarmadurasmh.service.exception.ServiceException;

import java.util.List;
import java.util.Objects;

/**
 * Presenter de la búsqueda y el detalle de amuletos.
 */
public final class CharmPresenter {

    private final CharmView view;
    private final CharmCatalogService charmService;
    private final ReferenceDataService referenceService;
    private final StatusReporter status;

    /**
     * @param view            vista a actualizar
     * @param charmService    servicios de consulta de amuletos
     * @param referenceService servicios de datos de referencia
     * @param status          salida de estado
     */
    public CharmPresenter(CharmView view, CharmCatalogService charmService,
                          ReferenceDataService referenceService, StatusReporter status) {
        this.view = Objects.requireNonNull(view, "view");
        this.charmService = Objects.requireNonNull(charmService, "charmService");
        this.referenceService = Objects.requireNonNull(referenceService, "referenceService");
        this.status = Objects.requireNonNull(status, "status");
    }

    /**
     * Carga el listado completo y las habilidades disponibles.
     */
    public void loadCharms() {
        loadSkills();
        try {
            view.showCharms(charmService.listCharms());
            view.clearDetail();
            status.report("Listado de amuletos actualizado");
        } catch (ServiceException e) {
            UiErrors.log(e);
            view.showError(e.getUserMessage());
        } catch (RuntimeException e) {
            UiErrors.log(e);
            view.showError(UiErrors.messageOf(e));
        }
    }

    /**
     * Carga las habilidades disponibles en el selector.
     */
    public void loadSkills() {
        try {
            List<NamedOption> skills = referenceService.listSkills();
            view.showSkills(skills);
        } catch (ServiceException e) {
            UiErrors.log(e);
            view.showError(e.getUserMessage());
        } catch (RuntimeException e) {
            UiErrors.log(e);
            view.showError(UiErrors.messageOf(e));
        }
    }

    /**
     * Busca amuletos que otorgan una habilidad.
     *
     * @param skillId identificador de habilidad, o un valor negativo si no hay selección
     */
    public void search(int skillId) {
        if (skillId < 0) {
            view.showError("Selecciona una habilidad para buscar amuletos.");
            return;
        }
        try {
            view.showCharms(charmService.findCharmsBySkill(skillId));
            view.clearDetail();
            status.report("Búsqueda de amuletos completada");
        } catch (ServiceException e) {
            UiErrors.log(e);
            view.showError(e.getUserMessage());
        } catch (RuntimeException e) {
            UiErrors.log(e);
            view.showError(UiErrors.messageOf(e));
        }
    }

    /**
     * Carga el detalle del amuleto seleccionado.
     *
     * @param charmId identificador del amuleto
     */
    public void selectCharm(int charmId) {
        try {
            charmService.getCharmDetail(charmId).ifPresentOrElse(view::showDetail, view::clearDetail);
        } catch (ServiceException e) {
            UiErrors.log(e);
            view.showError(e.getUserMessage());
        } catch (RuntimeException e) {
            UiErrors.log(e);
            view.showError(UiErrors.messageOf(e));
        }
    }

    /**
     * Recarga los datos tras un cambio de idioma.
     */
    public void reload() {
        loadCharms();
    }
}
