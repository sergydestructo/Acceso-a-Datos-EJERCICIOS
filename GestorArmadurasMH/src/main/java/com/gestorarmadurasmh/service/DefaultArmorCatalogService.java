package com.gestorarmadurasmh.service;

import com.gestorarmadurasmh.dao.exception.DaoException;
import com.gestorarmadurasmh.dao.interfaces.ArmorPieceDao;
import com.gestorarmadurasmh.dao.interfaces.ArmorSetDao;
import com.gestorarmadurasmh.dao.projection.ArmorPieceSummaryProjection;
import com.gestorarmadurasmh.dao.projection.ArmorSetSummaryProjection;
import com.gestorarmadurasmh.domain.enums.ArmorKind;
import com.gestorarmadurasmh.domain.enums.Rank;
import com.gestorarmadurasmh.domain.model.ArmorPiece;
import com.gestorarmadurasmh.domain.model.ArmorSet;
import com.gestorarmadurasmh.domain.model.CraftingMaterial;
import com.gestorarmadurasmh.domain.model.SkillRank;
import com.gestorarmadurasmh.service.dto.ArmorPieceDetail;
import com.gestorarmadurasmh.service.dto.ArmorPieceSummary;
import com.gestorarmadurasmh.service.dto.ArmorSetBonusView;
import com.gestorarmadurasmh.service.dto.ArmorSetDetail;
import com.gestorarmadurasmh.service.dto.ArmorSetSummary;
import com.gestorarmadurasmh.service.dto.MaterialView;
import com.gestorarmadurasmh.service.dto.SkillRankView;
import com.gestorarmadurasmh.service.exception.ServiceException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class DefaultArmorCatalogService implements ArmorCatalogService {

    private final ArmorSetDao armorSetDao;
    private final ArmorPieceDao armorPieceDao;
    private final LanguageContext languageContext;

    public DefaultArmorCatalogService(ArmorSetDao armorSetDao, ArmorPieceDao armorPieceDao, LanguageContext languageContext) {
        this.armorSetDao = Objects.requireNonNull(armorSetDao, "armorSetDao");
        this.armorPieceDao = Objects.requireNonNull(armorPieceDao, "armorPieceDao");
        this.languageContext = Objects.requireNonNull(languageContext, "languageContext");
    }

    @Override
    public List<ArmorSetSummary> listArmorSets() {
        try {
            return armorSetDao.findAllSummaries(languageContext.getLanguage()).stream()
                    .map(this::toSetSummary)
                    .toList();
        } catch (DaoException e) {
            throw new ServiceException("No se pudieron cargar los conjuntos de armadura.", e);
        }
    }

    @Override
    public Optional<ArmorSetDetail> getArmorSetDetail(int armorSetId) {
        try {
            return armorSetDao.findById(armorSetId, languageContext.getLanguage()).map(this::toSetDetail);
        } catch (DaoException e) {
            throw new ServiceException("No se pudo cargar el detalle del conjunto de armadura.", e);
        }
    }

    @Override
    public Optional<ArmorPieceDetail> getArmorPieceDetail(int armorPieceId) {
        try {
            Optional<ArmorPiece> piece = armorPieceDao.findById(armorPieceId, languageContext.getLanguage());
            if (piece.isEmpty()) {
                return Optional.empty();
            }
            String armorSetName = resolveArmorSetName(piece.get().getArmorSetId());
            return Optional.of(toPieceDetail(piece.get(), armorSetName));
        } catch (DaoException e) {
            throw new ServiceException("No se pudo cargar el detalle de la pieza de armadura.", e);
        }
    }

    @Override
    public List<ArmorPieceSummary> findArmorPiecesBySkill(int skillId) {
        try {
            return armorPieceDao.findSummariesBySkillId(skillId, languageContext.getLanguage()).stream()
                    .map(this::toPieceSummary)
                    .toList();
        } catch (DaoException e) {
            throw new ServiceException("No se pudieron buscar piezas por habilidad.", e);
        }
    }

    private String resolveArmorSetName(Integer armorSetId) {
        if (armorSetId == null) {
            return null;
        }
        return armorSetDao.findById(armorSetId, languageContext.getLanguage())
                .map(ArmorSet::getName)
                .orElse(null);
    }

    private ArmorSetSummary toSetSummary(ArmorSetSummaryProjection projection) {
        return new ArmorSetSummary(projection.id(), projection.name(), projection.pieceCount());
    }

    private ArmorSetDetail toSetDetail(ArmorSet armorSet) {
        return new ArmorSetDetail(
                armorSet.getId(),
                armorSet.getName(),
                armorSet.getBonuses().stream()
                        .map(bonus -> new ArmorSetBonusView(
                                bonus.getBonusKind(),
                                bonus.getRequiredPieces(),
                                bonus.getSkill().getId(),
                                bonus.getSkill().getName(),
                                bonus.getSkillRank().getId(),
                                bonus.getSkillRank().getLevel()))
                        .toList(),
                armorSet.getPieces().stream()
                        .map(piece -> new ArmorPieceSummary(
                                piece.getId(),
                                piece.getArmorSetId(),
                                piece.getName(),
                                piece.getKind(),
                                piece.getRank(),
                                piece.getRarity()))
                        .toList()
        );
    }

    private ArmorPieceSummary toPieceSummary(ArmorPieceSummaryProjection projection) {
        return new ArmorPieceSummary(
                projection.id(),
                projection.armorSetId(),
                projection.name(),
                ArmorKind.valueOf(projection.kind().toUpperCase()),
                Rank.valueOf(projection.rank().toUpperCase()),
                projection.rarity()
        );
    }

    private ArmorPieceDetail toPieceDetail(ArmorPiece piece, String armorSetName) {
        return new ArmorPieceDetail(
                piece.getId(),
                piece.getArmorSetId(),
                armorSetName,
                piece.getName(),
                piece.getDescription(),
                piece.getKind(),
                piece.getRank(),
                piece.getRarity(),
                piece.getDefenseBase(),
                piece.getDefenseMax(),
                piece.getResistances(),
                piece.getSlots(),
                piece.getSkills().stream().map(this::toSkillRankView).toList(),
                piece.getCraftingZenny(),
                piece.getCraftingMaterials().stream().map(this::toMaterialView).toList()
        );
    }

    private SkillRankView toSkillRankView(SkillRank skillRank) {
        return new SkillRankView(
                skillRank.getId(),
                skillRank.getSkillId(),
                skillRank.getName(),
                skillRank.getLevel(),
                skillRank.getDescription(),
                skillRank.getSetPiecesRequired()
        );
    }

    private MaterialView toMaterialView(CraftingMaterial material) {
        return new MaterialView(
                material.getItem().getId(),
                material.getItem().getName(),
                material.getQuantity(),
                material.getItem().getRarity()
        );
    }
}
