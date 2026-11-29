package com.gestorarmadurasmh.sync.model;

/**
 * Rango de habilidad validado, listo para persistir.
 *
 * @param id                 identificador del rango
 * @param skillId            identificador de la habilidad
 * @param level              nivel
 * @param setPiecesRequired  piezas requeridas en bonuses de set/grupo
 * @param nameEs             nombre en español
 * @param nameEn             nombre en inglés
 */
public record SkillRankWrite(
        int id,
        int skillId,
        int level,
        Integer setPiecesRequired,
        String nameEs,
        String nameEn
) {
}
