package com.gestorarmadurasmh.service.dto;

import com.gestorarmadurasmh.domain.enums.BonusKind;

/**
 * Vista de bonificación de conjunto para UI.
 *
 * @param bonusKind      tipo de bonificación
 * @param requiredPieces piezas requeridas
 * @param skillId        identificador de la habilidad
 * @param skillName      nombre localizado de la habilidad
 * @param skillRankId    identificador del rango de habilidad
 * @param skillLevel     nivel del rango de habilidad
 */
public record ArmorSetBonusView(
        BonusKind bonusKind,
        int requiredPieces,
        int skillId,
        String skillName,
        int skillRankId,
        int skillLevel
) {
}
