package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.ArmorCatalogService;
import com.gestorarmadurasmh.service.ReferenceDataService;
import com.gestorarmadurasmh.service.dto.NamedOption;
import com.gestorarmadurasmh.service.exception.ServiceException;

import java.util.List;
import java.util.Objects;

/**
 * Presenter de la búsqueda y el detalle de piezas de armadura.
 */
public final class ArmorPiecePresenter {

    private final ArmorPieceView view;
    private final ArmorCatalogService armorService;
    private final ReferenceDataService referenceService;
    private final StatusReporter status;

    /**
     * @param view           vista a actualizar
     * @param armorService   servicios de consulta de armaduras
     * @param referenceService servicios de datos de referencia
     * @param status         salida de estado
     */
    public ArmorPiecePresenter(ArmorPieceView view, ArmorCatalogService armorService,
                               ReferenceDataService referenceService, StatusReporter status) {
        this.view = Objects.requireNonNull(view, "view");
        this.armorService = Objects.requireNonNull(armorService, "armorService");
        this.referenceService = Objects.requireNonNull(referenceService, "referenceService");
        this.status = Objects.requireNonNull(status, "status");
    }

    /**
     * Carga las habilidades disponibles en el selector.
     */
    public void loadSkills() {
        try {
            List<NamedOption> skills = referenceService.listSkills();
            view.showSkills(skills);
            status.report(skills.size() + " habilidades disponibles");
        } catch (ServiceException e) {
            UiErrors.log(e);
            view.showError(e.getUserMessage());
        } catch (RuntimeException e) {
            UiErrors.log(e);
            view.showError(UiErrors.messageOf(e));
        }
    }

    /**
     * Busca piezas que otorgan una habilidad.
     *
     * @param skillId identificador de habilidad, o un valor negativo si no hay selección
     */
    public void search(int skillId) {
        if (skillId < 0) {
            view.showError("Selecciona una habilidad para buscar piezas.");
            return;
        }
        try {
            view.showPieces(armorService.findArmorPiecesBySkill(skillId));
            view.clearDetail();
            status.report("Búsqueda de piezas completada");
        } catch (ServiceException e) {
            UiErrors.log(e);
            view.showError(e.getUserMessage());
        } catch (RuntimeException e) {
            UiErrors.log(e);
            view.showError(UiErrors.messageOf(e));
        }
    }

    /**
     * Muestra el detalle de una pieza, por ejemplo desde el detalle de un conjunto.
     *
     * @param armorPieceId identificador de la pieza
     */
    public void showPiece(int armorPieceId) {
        try {
            armorService.getArmorPieceDetail(armorPieceId).ifPresentOrElse(view::showDetail,
                    () -> view.showError("No se encontró la pieza seleccionada."));
        } catch (ServiceException e) {
            UiErrors.log(e);
            view.showError(e.getUserMessage());
        } catch (RuntimeException e) {
            UiErrors.log(e);
            view.showError(UiErrors.messageOf(e));
        }
    }

    /**
     * Recarga los selectores y vacía los resultados tras un cambio de idioma.
     */
    public void reload() {
        loadSkills();
        view.showPieces(List.of());
        view.clearDetail();
    }
}
