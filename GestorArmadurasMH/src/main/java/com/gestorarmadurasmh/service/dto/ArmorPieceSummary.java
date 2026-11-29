package com.gestorarmadurasmh.service.dto;

import com.gestorarmadurasmh.domain.enums.ArmorKind;
import com.gestorarmadurasmh.domain.enums.Rank;

/**
 * Resumen de pieza de armadura para listados y búsquedas.
 *
 * @param id         identificador de la pieza
 * @param armorSetId identificador del conjunto, si existe
 * @param name       nombre localizado
 * @param kind       tipo de pieza
 * @param rank       rango de la pieza
 * @param rarity     rareza
 */
public record ArmorPieceSummary(
        int id,
        Integer armorSetId,
        String name,
        ArmorKind kind,
        Rank rank,
        int rarity
) {
}
