package com.gestorarmadurasmh.api.dto;

/**
 * Cuerpo de error devuelto por la API cuando una petición no es correcta.
 *
 * @param error detalle del error
 */
public record ApiErrorDto(ErrorDto error) {

    /**
     * Detalle normalizado de un error de la API.
     *
     * @param code    identificador estable de la clase de error
     * @param message descripción legible del error
     */
    public record ErrorDto(String code, String message) {
    }
}
