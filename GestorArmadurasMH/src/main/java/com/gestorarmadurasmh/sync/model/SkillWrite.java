package com.gestorarmadurasmh.sync.model;

import java.util.List;

/**
 * Habilidad validada con sus dos localizaciones y rangos.
 *
 * @param id        identificador de la habilidad
 * @param gameId    identificador en los archivos del juego
 * @param kind      categoría de la habilidad
 * @param iconId    identificador del icono
 * @param iconKind  categoría del icono
 * @param nameEs    nombre en español
 * @param nameEn    nombre en inglés
 * @param ranks     rangos de la habilidad
 */
public record SkillWrite(
        int id,
        Integer gameId,
        String kind,
        Integer iconId,
        String iconKind,
        String nameEs,
        String nameEn,
        List<SkillRankWrite> ranks
) {
}
