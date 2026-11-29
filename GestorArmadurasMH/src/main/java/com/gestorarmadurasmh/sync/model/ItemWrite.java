package com.gestorarmadurasmh.sync.model;

/**
 * Objeto validado, listo para persistir.
 *
 * @param id          identificador del objeto
 * @param gameId      identificador en los archivos del juego
 * @param rarity      rareza
 * @param value       valor de venta
 * @param carryLimit  límite de transporte
 * @param iconId      identificador del icono
 * @param iconKind    categoría del icono
 * @param iconColorId identificador del color
 * @param iconColor   nombre del color
 * @param nameEs      nombre en español
 * @param nameEn      nombre en inglés
 */
public record ItemWrite(
        int id,
        Integer gameId,
        int rarity,
        int value,
        int carryLimit,
        Integer iconId,
        String iconKind,
        Integer iconColorId,
        String iconColor,
        String nameEs,
        String nameEn
) {
}
