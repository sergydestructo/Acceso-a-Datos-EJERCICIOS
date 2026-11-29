package com.gestorarmadurasmh.sync.model;

import java.util.List;

/**
 * Pieza de armadura validada con sus relaciones.
 *
 * @param id            identificador de la pieza
 * @param armorSetId    identificador del conjunto, o null si no pertenece a uno
 * @param kind          ranura de equipamiento
 * @param rank          rango de cazador
 * @param rarity        rareza
 * @param defenseBase   defensa base
 * @param defenseMax    defensa máxima
 * @param resistFire    resistencia al fuego
 * @param resistWater   resistencia al agua
 * @param resistIce     resistencia al hielo
 * @param resistThunder resistencia al rayo
 * @param resistDragon  resistencia al draco
 * @param craftingZenny coste de crafteo
 * @param nameEs        nombre en español
 * @param nameEn        nombre en inglés
 * @param slots         niveles de las ranuras
 * @param skillRankIds  rangos de habilidad concedidos
 * @param materials     materiales de crafteo
 */
public record ArmorPieceWrite(
        int id,
        Integer armorSetId,
        String kind,
        String rank,
        int rarity,
        int defenseBase,
        int defenseMax,
        int resistFire,
        int resistWater,
        int resistIce,
        int resistThunder,
        int resistDragon,
        Integer craftingZenny,
        String nameEs,
        String nameEn,
        List<Integer> slots,
        List<Integer> skillRankIds,
        List<MaterialWrite> materials
) {
}
