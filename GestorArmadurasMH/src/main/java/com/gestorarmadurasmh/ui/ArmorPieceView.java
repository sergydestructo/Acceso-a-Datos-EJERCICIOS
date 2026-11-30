package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.dto.ArmorPieceDetail;
import com.gestorarmadurasmh.service.dto.ArmorPieceSummary;
import com.gestorarmadurasmh.service.dto.NamedOption;

import java.util.List;

/**
 * Vista del buscador y detalle de piezas de armadura.
 */
public interface ArmorPieceView {

    /**
     * Muestra las habilidades disponibles como opciones de búsqueda.
     *
     * @param skills opciones a mostrar
     */
    void showSkills(List<NamedOption> skills);

    /**
     * Muestra el resultado de una búsqueda.
     *
     * @param pieces resúmenes a mostrar
     */
    void showPieces(List<ArmorPieceSummary> pieces);

    /**
     * Muestra el detalle de una pieza.
     *
     * @param detail detalle a mostrar
     */
    void showDetail(ArmorPieceDetail detail);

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
