package com.gestorarmadurasmh.api.dto;

/**
 * Valores de defensa de una pieza de armadura.
 *
 * @param base defensa base
 * @param max  defensa máxima sin mejoras
 */
public record ArmorDefenseDto(int base, int max) {
}
