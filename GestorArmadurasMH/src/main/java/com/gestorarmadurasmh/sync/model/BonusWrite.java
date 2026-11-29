package com.gestorarmadurasmh.sync.model;

/**
 * Bonificación de conjunto o grupo validada.
 *
 * @param armorSetId     identificador del conjunto
 * @param bonusKind      {@code set} o {@code group}
 * @param requiredPieces piezas necesarias para activarla
 * @param skillId        identificador de la habilidad
 * @param skillRankId    identificador del rango que activa la bonificación
 */
public record BonusWrite(
        int armorSetId,
        String bonusKind,
        int requiredPieces,
        int skillId,
        int skillRankId
) {
}
