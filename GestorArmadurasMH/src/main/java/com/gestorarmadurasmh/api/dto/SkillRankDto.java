package com.gestorarmadurasmh.api.dto;

/**
 * Rango de una habilidad tal como aparece en los endpoints de la API.
 *
 * @param id                 identificador del rango
 * @param skill              referencia a la habilidad propietaria
 * @param level              nivel de la habilidad
 * @param name               nombre del rango, distinto de null solo en bonuses de set/grupo
 * @param description        descripción del rango
 * @param setPiecesRequired  piezas necesarias, distinto de null solo en bonuses de set/grupo
 */
public record SkillRankDto(
        int id,
        IdDto skill,
        int level,
        String name,
        String description,
        Integer setPiecesRequired
) {
}
