package com.gestorarmadurasmh.sync.model;

/**
 * Material de crafteo validado, listo para persistir.
 *
 * @param itemId   identificador del objeto
 * @param quantity cantidad necesaria
 */
public record MaterialWrite(int itemId, int quantity) {
}
