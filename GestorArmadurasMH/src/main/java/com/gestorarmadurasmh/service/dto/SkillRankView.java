package com.gestorarmadurasmh.service.dto;

/**
 * Vista de rango de habilidad para UI.
 *
 * @param skillRankId        identificador del rango
 * @param skillId            identificador de la habilidad
 * @param skillName          nombre localizado de la habilidad
 * @param level              nivel del rango
 * @param description        descripción localizada del rango
 * @param setPiecesRequired  piezas requeridas para bonificaciones de set/grupo, si aplica
 */
public record SkillRankView(
        int skillRankId,
        int skillId,
        String skillName,
        int level,
        String description,
        Integer setPiecesRequired
) {
}
