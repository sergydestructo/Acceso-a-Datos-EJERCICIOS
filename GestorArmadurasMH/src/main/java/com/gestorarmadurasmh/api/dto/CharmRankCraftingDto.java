package com.gestorarmadurasmh.api.dto;

import java.util.List;

/**
 * Información de crafteo de un rango de amuleto.
 *
 * @param id        identificador del registro de crafteo
 * @param craftable si el rango se puede craftear directamente
 * @param zennyCost coste en zenny
 * @param materials materiales necesarios
 * @param charmRank referencia al rango de amuleto
 */
public record CharmRankCraftingDto(
        int id,
        boolean craftable,
        Integer zennyCost,
        List<CraftingCostDto> materials,
        IdDto charmRank
) {
}
