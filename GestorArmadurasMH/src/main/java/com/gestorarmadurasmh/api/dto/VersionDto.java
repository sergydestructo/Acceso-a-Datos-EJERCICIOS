package com.gestorarmadurasmh.api.dto;

/**
 * Versión de los datos de la API, obtenida del endpoint {@code /version}.
 *
 * @param version marca temporal de la última actualización de los importadores
 */
public record VersionDto(String version) {
}
