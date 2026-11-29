package com.gestorarmadurasmh.service;

import com.gestorarmadurasmh.service.dto.NamedOption;

import java.util.List;

/**
 * Proporciona datos de referencia para selectores de búsqueda.
 */
public interface ReferenceDataService {

    List<NamedOption> listSkills();
}
