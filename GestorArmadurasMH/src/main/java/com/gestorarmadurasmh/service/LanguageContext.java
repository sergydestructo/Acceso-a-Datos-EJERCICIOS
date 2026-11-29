package com.gestorarmadurasmh.service;

import com.gestorarmadurasmh.domain.enums.Language;

/**
 * Gestiona el idioma activo utilizado por los servicios de consulta.
 */
public interface LanguageContext {

    /**
     * Obtiene el idioma activo.
     *
     * @return idioma actual
     */
    Language getLanguage();

    /**
     * Establece el idioma activo.
     *
     * @param language idioma a activar
     */
    void setLanguage(Language language);
}
