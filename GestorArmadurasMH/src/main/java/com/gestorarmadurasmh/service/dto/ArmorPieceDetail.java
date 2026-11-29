package com.gestorarmadurasmh.service.dto;

import com.gestorarmadurasmh.domain.enums.ArmorKind;
import com.gestorarmadurasmh.domain.enums.Rank;
import com.gestorarmadurasmh.domain.model.ResistanceType;

import java.util.List;
import java.util.Map;

/**
 * Detalle completo de pieza de armadura para UI.
 *
 * @param id                identificador de la pieza
 * @param armorSetId        identificador del conjunto, si existe
 * @param armorSetName      nombre localizado del conjunto, si existe
 * @param name              nombre localizado
 * @param description       descripción localizada
 * @param kind              tipo de pieza
 * @param rank              rango
 * @param rarity            rareza
 * @param defenseBase       defensa base
 * @param defenseMax        defensa máxima
 * @param resistances       resistencias elementales
 * @param slots             niveles de ranuras
 * @param skills            habilidades de la pieza
 * @param craftingZenny     coste en zenny, si existe
 * @param materials         materiales de fabricación
 */
public record ArmorPieceDetail(
        int id,
        Integer armorSetId,
        String armorSetName,
        String name,
        String description,
        ArmorKind kind,
        Rank rank,
        int rarity,
        int defenseBase,
        int defenseMax,
        Map<ResistanceType, Integer> resistances,
        List<Integer> slots,
        List<SkillRankView> skills,
        Integer craftingZenny,
        List<MaterialView> materials
) {
    public ArmorPieceDetail {
        resistances = Map.copyOf(resistances);
        slots = List.copyOf(slots);
        skills = List.copyOf(skills);
        materials = List.copyOf(materials);
    }
}
