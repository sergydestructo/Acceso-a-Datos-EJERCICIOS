package com.gestorarmadurasmh.service.dto;

import java.util.List;

/**
 * Detalle de conjunto de armadura para UI.
 *
 * @param id      identificador del conjunto
 * @param name    nombre localizado
 * @param bonuses bonificaciones del conjunto
 * @param pieces  piezas pertenecientes al conjunto
 */
public record ArmorSetDetail(
        int id,
        String name,
        List<ArmorSetBonusView> bonuses,
        List<ArmorPieceSummary> pieces
) {
    public ArmorSetDetail {
        bonuses = List.copyOf(bonuses);
        pieces = List.copyOf(pieces);
    }
}
