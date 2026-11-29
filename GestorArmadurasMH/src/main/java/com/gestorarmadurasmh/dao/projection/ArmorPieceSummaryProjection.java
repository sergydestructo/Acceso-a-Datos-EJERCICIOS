package com.gestorarmadurasmh.dao.projection;

/**
 * Proyección ligera de pieza de armadura para listados y búsquedas.
 *
 * @param id         identificador de la pieza
 * @param armorSetId identificador del conjunto, si existe
 * @param name       nombre localizado
 * @param kind       tipo de pieza
 * @param rank       rango
 * @param rarity     rareza
 */
public record ArmorPieceSummaryProjection(
        int id,
        Integer armorSetId,
        String name,
        String kind,
        String rank,
        int rarity
) {
}
