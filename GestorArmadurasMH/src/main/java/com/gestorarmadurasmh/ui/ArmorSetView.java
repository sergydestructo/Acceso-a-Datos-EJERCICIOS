package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.dto.ArmorSetDetail;
import com.gestorarmadurasmh.service.dto.ArmorSetSummary;

import java.util.List;

/**
 * Vista del listado y detalle de conjuntos de armadura.
 */
public interface ArmorSetView {

    /**
     * Muestra los conjuntos disponibles.
     *
     * @param sets resúmenes a mostrar
     */
    void showSets(List<ArmorSetSummary> sets);

    /**
     * Muestra el detalle de un conjunto.
     *
     * @param detail detalle a mostrar
     */
    void showDetail(ArmorSetDetail detail);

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
