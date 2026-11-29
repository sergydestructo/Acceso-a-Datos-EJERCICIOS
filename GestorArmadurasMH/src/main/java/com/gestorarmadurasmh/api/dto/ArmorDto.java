package com.gestorarmadurasmh.api.dto;

import java.util.List;

/**
 * Pieza de armadura devuelta por el endpoint {@code /armor}.
 *
 * @param id          identificador de la pieza
 * @param name        nombre localizado
 * @param description descripción localizada
 * @param kind        ranura de equipamiento
 * @param rank        grupo de rango de cazador
 * @param rarity      rareza
 * @param defense     valores de defensa
 * @param resistances resistencias elementales
 * @param slots       niveles máximos de las ranuras de decoración
 * @param skills      rangos de habilidad concedidos
 * @param armorSet    referencia al conjunto al que pertenece
 * @param crafting    información de crafteo
 */
public record ArmorDto(
        int id,
        String name,
        String description,
        String kind,
        String rank,
        int rarity,
        ArmorDefenseDto defense,
        ArmorResistancesDto resistances,
        List<Integer> slots,
        List<SkillRankDto> skills,
        IdDto armorSet,
        ArmorCraftingDto crafting
) {
}
