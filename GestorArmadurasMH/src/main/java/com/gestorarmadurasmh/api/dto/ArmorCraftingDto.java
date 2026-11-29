package com.gestorarmadurasmh.api.dto;

import java.util.List;

/**
 * Información de crafteo de una pieza de armadura.
 *
 * @param id        identificador del registro de crafteo
 * @param zennyCost coste en zenny
 * @param materials materiales necesarios
 * @param armor     referencia a la pieza de armadura
 */
public record ArmorCraftingDto(
        int id,
        Integer zennyCost,
        List<CraftingCostDto> materials,
        IdDto armor
) {
}
