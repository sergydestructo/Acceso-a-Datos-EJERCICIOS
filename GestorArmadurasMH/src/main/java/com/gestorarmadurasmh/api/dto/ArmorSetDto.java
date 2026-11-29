package com.gestorarmadurasmh.api.dto;

import java.util.List;

/**
 * Conjunto de armadura devuelto por el endpoint {@code /armor/sets}.
 *
 * @param id              identificador del conjunto
 * @param gameId          identificador en los archivos del juego
 * @param name            nombre localizado
 * @param setBonusSkill   habilidad de bonus de conjunto
 * @param groupBonusSkill habilidad de bonus de grupo
 * @param pieces          piezas completas del conjunto, importadas desde el endpoint {@code /armor}
 */
public record ArmorSetDto(
        int id,
        Integer gameId,
        String name,
        SkillDto setBonusSkill,
        SkillDto groupBonusSkill,
        List<ArmorDto> pieces
) {
}
