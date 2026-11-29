package com.gestorarmadurasmh.api.dto;

/**
 * Material de crafteo con la cantidad necesaria.
 *
 * @param item     referencia al objeto necesario
 * @param quantity cantidad requerida
 */
public record CraftingCostDto(IdDto item, int quantity) {
}
