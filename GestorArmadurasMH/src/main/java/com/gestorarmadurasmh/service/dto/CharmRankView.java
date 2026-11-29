package com.gestorarmadurasmh.service.dto;

import java.util.List;

/**
 * Vista de rango de amuleto para UI.
 *
 * @param id            identificador del rango
 * @param level         nivel del rango
 * @param name          nombre localizado
 * @param description   descripción localizada
 * @param rarity        rareza
 * @param craftable     indica si es fabricable
 * @param craftingZenny coste en zenny, si existe
 * @param skills        habilidades otorgadas
 * @param materials     materiales de fabricación
 */
public record CharmRankView(
        int id,
        int level,
        String name,
        String description,
        int rarity,
        boolean craftable,
        Integer craftingZenny,
        List<SkillRankView> skills,
        List<MaterialView> materials
) {
    public CharmRankView {
        skills = List.copyOf(skills);
        materials = List.copyOf(materials);
    }
}
