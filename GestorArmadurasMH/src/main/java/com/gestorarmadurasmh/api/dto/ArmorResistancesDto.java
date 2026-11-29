package com.gestorarmadurasmh.api.dto;

/**
 * Resistencias elementales de una pieza de armadura.
 *
 * @param fire    resistencia al fuego
 * @param water   resistencia al agua
 * @param ice     resistencia al hielo
 * @param thunder resistencia al rayo
 * @param dragon  resistencia al draco
 */
public record ArmorResistancesDto(int fire, int water, int ice, int thunder, int dragon) {
}
