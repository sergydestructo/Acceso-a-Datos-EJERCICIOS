package com.gestorarmadurasmh.api.dto;

import java.util.List;

/**
 * Rango de amuleto devuelto dentro del endpoint {@code /charms}.
 *
 * @param id          identificador del rango
 * @param level       nivel del rango
 * @param rarity      rareza
 * @param name        nombre localizado
 * @param description descripción localizada
 * @param skills      rangos de habilidad concedidos
 * @param crafting    información de crafteo
 * @param charm       referencia al amuleto propietario
 */
public record CharmRankDto(
        int id,
        int level,
        int rarity,
        String name,
        String description,
        List<SkillRankDto> skills,
        CharmRankCraftingDto crafting,
        IdDto charm
) {
}
