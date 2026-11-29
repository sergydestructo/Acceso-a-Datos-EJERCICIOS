package com.gestorarmadurasmh.dao.projection;

/**
 * Proyección ligera de amuleto para listados.
 *
 * @param id          identificador del amuleto
 * @param displayName nombre representativo (rango de mayor nivel)
 * @param rankCount   número de rangos
 * @param maxRarity   rareza máxima
 * @param randomized  indica si es aleatorio
 */
public record CharmSummaryProjection(
        int id,
        String displayName,
        int rankCount,
        int maxRarity,
        boolean randomized
) {
}
