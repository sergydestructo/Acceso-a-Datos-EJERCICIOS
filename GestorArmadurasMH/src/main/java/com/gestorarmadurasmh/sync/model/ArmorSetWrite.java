package com.gestorarmadurasmh.sync.model;

/**
 * Conjunto de armadura validado, listo para persistir.
 *
 * @param id     identificador del conjunto
 * @param gameId identificador en los archivos del juego
 * @param nameEs nombre en español
 * @param nameEn nombre en inglés
 */
public record ArmorSetWrite(int id, Integer gameId, String nameEs, String nameEn) {
}
