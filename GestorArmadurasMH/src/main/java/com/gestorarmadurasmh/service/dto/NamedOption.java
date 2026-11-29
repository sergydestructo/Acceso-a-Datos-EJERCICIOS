package com.gestorarmadurasmh.service.dto;

/**
 * Opción simple para selectores de búsqueda en UI.
 *
 * @param id   identificador de la entidad
 * @param name nombre localizado
 */
public record NamedOption(int id, String name) {
}
