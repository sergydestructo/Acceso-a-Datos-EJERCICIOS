package com.gestorarmadurasmh.service.dto;

/**
 * Resumen de amuleto para listados.
 *
 * <p>El nombre mostrado corresponde al rango con mayor nivel del amuleto.</p>
 *
 * @param id          identificador del amuleto
 * @param displayName nombre representativo del amuleto
 * @param rankCount   número de rangos
 * @param maxRarity   rareza máxima entre sus rangos
 * @param randomized  indica si es aleatorio
 */
public record CharmSummary(
        int id,
        String displayName,
        int rankCount,
        int maxRarity,
        boolean randomized
) {
}
