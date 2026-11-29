package com.gestorarmadurasmh.dao.projection;

/**
 * Proyección ligera de conjunto de armadura para listados.
 *
 * @param id         identificador del conjunto
 * @param name       nombre localizado
 * @param pieceCount número de piezas asociadas
 */
public record ArmorSetSummaryProjection(int id, String name, int pieceCount) {
}
