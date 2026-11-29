package com.gestorarmadurasmh.service;

import com.gestorarmadurasmh.dao.exception.DaoException;
import com.gestorarmadurasmh.dao.interfaces.CharmDao;
import com.gestorarmadurasmh.dao.projection.CharmSummaryProjection;
import com.gestorarmadurasmh.domain.model.Charm;
import com.gestorarmadurasmh.domain.model.CharmRank;
import com.gestorarmadurasmh.domain.model.CraftingMaterial;
import com.gestorarmadurasmh.domain.model.SkillRank;
import com.gestorarmadurasmh.service.dto.CharmDetail;
import com.gestorarmadurasmh.service.dto.CharmRankView;
import com.gestorarmadurasmh.service.dto.CharmSummary;
import com.gestorarmadurasmh.service.dto.MaterialView;
import com.gestorarmadurasmh.service.dto.SkillRankView;
import com.gestorarmadurasmh.service.exception.ServiceException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class DefaultCharmCatalogService implements CharmCatalogService {

    private final CharmDao charmDao;
    private final LanguageContext languageContext;

    public DefaultCharmCatalogService(CharmDao charmDao, LanguageContext languageContext) {
        this.charmDao = Objects.requireNonNull(charmDao, "charmDao");
        this.languageContext = Objects.requireNonNull(languageContext, "languageContext");
    }

    @Override
    public List<CharmSummary> listCharms() {
        try {
            return charmDao.findAllSummaries(languageContext.getLanguage()).stream()
                    .map(this::toSummary)
                    .toList();
        } catch (DaoException e) {
            throw new ServiceException("No se pudieron cargar los amuletos.", e);
        }
    }

    @Override
    public List<CharmSummary> findCharmsBySkill(int skillId) {
        try {
            return charmDao.findSummariesBySkillId(skillId, languageContext.getLanguage()).stream()
                    .map(this::toSummary)
                    .toList();
        } catch (DaoException e) {
            throw new ServiceException("No se pudieron buscar amuletos por habilidad.", e);
        }
    }

    @Override
    public Optional<CharmDetail> getCharmDetail(int charmId) {
        try {
            return charmDao.findById(charmId, languageContext.getLanguage()).map(this::toDetail);
        } catch (DaoException e) {
            throw new ServiceException("No se pudo cargar el detalle del amuleto.", e);
        }
    }

    private CharmSummary toSummary(CharmSummaryProjection projection) {
        return new CharmSummary(
                projection.id(),
                projection.displayName(),
                projection.rankCount(),
                projection.maxRarity(),
                projection.randomized()
        );
    }

    private CharmDetail toDetail(Charm charm) {
        return new CharmDetail(
                charm.getId(),
                charm.getGameId(),
                charm.isRandomized(),
                charm.getRanks().stream().map(this::toRankView).toList()
        );
    }

    private CharmRankView toRankView(CharmRank rank) {
        return new CharmRankView(
                rank.getId(),
                rank.getLevel(),
                rank.getName(),
                rank.getDescription(),
                rank.getRarity(),
                rank.isCraftable(),
                rank.getCraftingZenny(),
                rank.getSkills().stream().map(this::toSkillRankView).toList(),
                rank.getCraftingMaterials().stream().map(this::toMaterialView).toList()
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
