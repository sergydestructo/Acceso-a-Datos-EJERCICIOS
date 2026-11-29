package com.gestorarmadurasmh.api.dto;

import java.util.List;

/**
 * Habilidad devuelta por el endpoint {@code /skills}.
 *
 * @param id          identificador de la habilidad
 * @param gameId      identificador en los archivos del juego
 * @param name        nombre localizado
 * @param kind        categoría de la habilidad
 * @param description descripción localizada
 * @param ranks       rangos asociados a la habilidad
 * @param icon        icono de la habilidad
 */
public record SkillDto(
        int id,
        Integer gameId,
        String name,
        String kind,
        String description,
        List<SkillRankDto> ranks,
        IconDto icon
) {
}
