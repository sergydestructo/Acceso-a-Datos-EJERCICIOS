package com.gestorarmadurasmh.service;

import com.gestorarmadurasmh.service.dto.ArmorPieceDetail;
import com.gestorarmadurasmh.service.dto.ArmorPieceSummary;
import com.gestorarmadurasmh.service.dto.ArmorSetDetail;
import com.gestorarmadurasmh.service.dto.ArmorSetSummary;

import java.util.List;
import java.util.Optional;

/**
 * Casos de uso de consulta de armaduras para la UI.
 */
public interface ArmorCatalogService {

    List<ArmorSetSummary> listArmorSets();

    Optional<ArmorSetDetail> getArmorSetDetail(int armorSetId);

    Optional<ArmorPieceDetail> getArmorPieceDetail(int armorPieceId);

    List<ArmorPieceSummary> findArmorPiecesBySkill(int skillId);
}
