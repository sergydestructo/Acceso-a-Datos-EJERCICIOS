package com.gestorarmadurasmh.service;

import com.gestorarmadurasmh.service.dto.CharmDetail;
import com.gestorarmadurasmh.service.dto.CharmSummary;

import java.util.List;
import java.util.Optional;

/**
 * Casos de uso de consulta de amuletos para la UI.
 */
public interface CharmCatalogService {

    List<CharmSummary> listCharms();

    List<CharmSummary> findCharmsBySkill(int skillId);

    Optional<CharmDetail> getCharmDetail(int charmId);
}
