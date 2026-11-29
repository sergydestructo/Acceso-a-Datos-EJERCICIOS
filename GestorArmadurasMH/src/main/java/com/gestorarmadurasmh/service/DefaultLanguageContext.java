package com.gestorarmadurasmh.service;

import com.gestorarmadurasmh.domain.enums.Language;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Implementación simple y thread-safe del contexto de idioma.
 */
public class DefaultLanguageContext implements LanguageContext {

    private final AtomicReference<Language> language;

    public DefaultLanguageContext() {
        this(Language.ES);
    }

    public DefaultLanguageContext(Language initialLanguage) {
        this.language = new AtomicReference<>(Objects.requireNonNull(initialLanguage, "initialLanguage"));
    }

    @Override
    public Language getLanguage() {
        return language.get();
    }

    @Override
    public void setLanguage(Language language) {
        this.language.set(Objects.requireNonNull(language, "language"));
    }
}
