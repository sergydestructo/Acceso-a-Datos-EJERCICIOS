package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.dto.CharmDetail;
import com.gestorarmadurasmh.service.dto.CharmSummary;
import com.gestorarmadurasmh.service.dto.NamedOption;

import java.util.List;

/**
 * Vista del buscador y detalle de amuletos.
 */
public interface CharmView {

    /**
     * Muestra las habilidades disponibles como opciones de búsqueda.
     *
     * @param skills opciones a mostrar
     */
    void showSkills(List<NamedOption> skills);

    /**
     * Muestra los amuletos disponibles o el resultado de una búsqueda.
     *
     * @param charms resúmenes a mostrar
     */
    void showCharms(List<CharmSummary> charms);

    /**
     * Muestra el detalle de un amuleto.
     *
     * @param detail detalle a mostrar
     */
    void showDetail(CharmDetail detail);

    /**
     * Vacía el panel de detalle.
     */
    void clearDetail();

    /**
     * Muestra un mensaje de error al usuario.
     *
     * @param message mensaje legible
     */
    void showError(String message);
}
