package com.gestorarmadurasmh.api.dto;

/**
 * Objeto devuelto por el endpoint {@code /items}.
 *
 * @param id          identificador del objeto
 * @param gameId      identificador en los archivos del juego
 * @param name        nombre localizado
 * @param description descripción localizada
 * @param rarity      rareza del objeto
 * @param value       valor de venta
 * @param carryLimit  límite de transporte
 * @param icon        icono del objeto
 */
public record ItemDto(
        int id,
        Integer gameId,
        String name,
        String description,
        int rarity,
        int value,
        int carryLimit,
        IconDto icon
) {
}
