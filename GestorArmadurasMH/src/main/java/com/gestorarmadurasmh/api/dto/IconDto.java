package com.gestorarmadurasmh.api.dto;

/**
 * Información gráfica asociada a una habilidad o a un objeto.
 *
 * @param id       identificador del icono en los archivos del juego
 * @param kind     categoría textual del icono
 * @param colorId  identificador del color en los archivos del juego
 * @param color    nombre del color
 */
public record IconDto(Integer id, String kind, Integer colorId, String color) {
}
