package com.gestorarmadurasmh.sync.model;

import java.util.List;

/**
 * Rango de amuleto validado con sus relaciones.
 *
 * @param id            identificador del rango
 * @param charmId       identificador del amuleto
 * @param level         nivel
 * @param rarity        rareza
 * @param craftable     si se puede craftear directamente
 * @param craftingZenny coste de crafteo
 * @param nameEs        nombre en español
 * @param nameEn        nombre en inglés
 * @param skillRankIds  rangos de habilidad concedidos
 * @param materials     materiales de crafteo
 */
public record CharmRankWrite(
        int id,
        int charmId,
        int level,
        int rarity,
        boolean craftable,
        Integer craftingZenny,
        String nameEs,
        String nameEn,
        List<Integer> skillRankIds,
        List<MaterialWrite> materials
) {
}
