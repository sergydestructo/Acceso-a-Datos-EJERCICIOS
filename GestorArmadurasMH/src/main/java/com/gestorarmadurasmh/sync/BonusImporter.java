package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.api.dto.ArmorSetDto;
import com.gestorarmadurasmh.api.dto.SkillDto;
import com.gestorarmadurasmh.api.dto.SkillRankDto;
import com.gestorarmadurasmh.domain.enums.BonusKind;
import com.gestorarmadurasmh.sync.model.BonusWrite;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Importador de bonificaciones de conjunto y grupo a partir de {@code /armor/sets}.
 */
public class BonusImporter implements SyncImporter<ArmorSetDto> {

    @Override
    public Endpoint endpoint() {
        return Endpoint.ARMOR_SETS_BONUS;
    }

    @Override
    public void importAll(List<ArmorSetDto> en, List<ArmorSetDto> es, SyncDao dao) {
        SyncValidator.assertSameIds(en, es, ArmorSetDto::id, endpoint().name());
        Map<Integer, ArmorSetDto> esById = es.stream()
                .collect(Collectors.toMap(ArmorSetDto::id, Function.identity()));

        en.forEach(setEn -> {
            ArmorSetDto setEs = esById.get(setEn.id());
            List<BonusWrite> bonuses = new ArrayList<>();
            addBonus(bonuses, setEn.id(), setEn.setBonusSkill(), setEs.setBonusSkill(),
                    BonusKind.SET);
            addBonus(bonuses, setEn.id(), setEn.groupBonusSkill(), setEs.groupBonusSkill(),
                    BonusKind.GROUP);
            dao.replaceBonuses(setEn.id(), bonuses);
        });
    }

    private void addBonus(List<BonusWrite> bonuses, int armorSetId, SkillDto skillEn, SkillDto skillEs,
                          BonusKind expectedKind) {
        if (skillEn == null) {
            if (skillEs != null) {
                throw new SyncException("Bonificación " + expectedKind + " presente solo en es para el set "
                        + armorSetId);
            }
            return;
        }
        if (skillEs == null) {
            throw new SyncException("Bonificación " + expectedKind + " presente solo en en para el set "
                    + armorSetId);
        }
        if (skillEn.id() != skillEs.id()) {
            throw new SyncException("Ids de bonificación distintos para el set " + armorSetId);
        }
        String context = "bonusSkill " + skillEn.id();
        BonusKind kind = SyncValidator.requireEnum(BonusKind.class, skillEn.kind(), "bonus.kind");
        if (kind != expectedKind) {
            throw new SyncException("Bonificación " + context + " esperada como " + expectedKind
                    + " pero la API devuelve " + kind);
        }
        SyncValidator.assertSameValue(skillEn.kind(), skillEs.kind(), "kind", context);
        SyncValidator.requireName(skillEs.name(), skillEn.name(), "bonusSkill", skillEn.id());
        SyncValidator.requireName(skillEn.name(), skillEs.name(), "bonusSkill", skillEn.id());

        SyncValidator.assertSameIds(skillEn.ranks(), skillEs.ranks(), SkillRankDto::id, context + " ranks");
        Map<Integer, SkillRankDto> esById = skillEs.ranks().stream()
                .collect(Collectors.toMap(SkillRankDto::id, Function.identity()));
        skillEn.ranks().forEach(rankEn -> {
            SkillRankDto rankEs = esById.get(rankEn.id());
            String rankContext = "skillRank " + rankEn.id();
            if (rankEn.skill() == null || rankEn.skill().id() != skillEn.id()) {
                throw new SyncException("Rango " + rankEn.id() + " sin habilidad padre válida");
            }
            if (rankEn.setPiecesRequired() == null || rankEn.setPiecesRequired() <= 0) {
                throw new SyncException("Rango " + rankEn.id() + " sin piezas requeridas válidas");
            }
            SyncValidator.assertSameValue(rankEn.level(), rankEs.level(), "level", rankContext);
            SyncValidator.assertSameValue(rankEn.setPiecesRequired(), rankEs.setPiecesRequired(),
                    "setPiecesRequired", rankContext);
            bonuses.add(new BonusWrite(
                    armorSetId,
                    kind.name().toLowerCase(Locale.ROOT),
                    rankEn.setPiecesRequired(),
                    skillEn.id(),
                    rankEn.id()
            ));
        });
    }
}
