package com.gestorarmadurasmh.service.dto;

/**
 * Resumen de conjunto de armadura para listados.
 *
 * @param id         identificador del conjunto
 * @param name       nombre localizado
 * @param pieceCount número de piezas del conjunto
 */
public record ArmorSetSummary(int id, String name, int pieceCount) {
}
