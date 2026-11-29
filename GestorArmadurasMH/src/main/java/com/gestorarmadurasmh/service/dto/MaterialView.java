package com.gestorarmadurasmh.service.dto;

/**
 * Vista de material de fabricación para UI.
 *
 * @param itemId   identificador del objeto
 * @param itemName nombre localizado del objeto
 * @param quantity cantidad necesaria
 * @param rarity   rareza del objeto
 */
public record MaterialView(int itemId, String itemName, int quantity, int rarity) {
}
