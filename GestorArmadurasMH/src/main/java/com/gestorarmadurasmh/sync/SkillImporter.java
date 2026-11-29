package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.api.dto.SkillDto;
import com.gestorarmadurasmh.api.dto.SkillRankDto;
import com.gestorarmadurasmh.domain.enums.SkillKind;
import com.gestorarmadurasmh.sync.model.SkillRankWrite;
import com.gestorarmadurasmh.sync.model.SkillWrite;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Importador de habilidades, sus rangos y sus dos localizaciones.
 */
public class SkillImporter implements SyncImporter<SkillDto> {

    @Override
    public Endpoint endpoint() {
        return Endpoint.SKILLS;
    }

    @Override
    public void importAll(List<SkillDto> en, List<SkillDto> es, SyncDao dao) {
        SyncValidator.assertSameIds(en, es, SkillDto::id, endpoint().name());
        Map<Integer, SkillDto> esById = es.stream()
                .collect(Collectors.toMap(SkillDto::id, Function.identity()));

        en.forEach(skillEn -> {
            SkillDto skillEs = esById.get(skillEn.id());
            String context = "skill " + skillEn.id();
            SkillKind kind = SyncValidator.requireEnum(SkillKind.class, skillEn.kind(), "skill.kind");
            SyncValidator.assertSameValue(skillEn.gameId(), skillEs.gameId(), "gameId", context);
            SyncValidator.assertSameValue(skillEn.kind(), skillEs.kind(), "kind", context);
            String nameEs = SyncValidator.requireName(skillEs.name(), skillEn.name(), "skill", skillEn.id());
            String nameEn = SyncValidator.requireName(skillEn.name(), skillEs.name(), "skill", skillEn.id());

            dao.writeSkill(new SkillWrite(
                    skillEn.id(),
                    skillEn.gameId(),
                    kind.name().toLowerCase(Locale.ROOT),
                    skillEn.icon() == null ? null : skillEn.icon().id(),
                    skillEn.icon() == null ? null : skillEn.icon().kind(),
                    nameEs,
                    nameEn,
                    ranks(skillEn, skillEs)
            ));
        });
    }

    private List<SkillRankWrite> ranks(SkillDto skillEn, SkillDto skillEs) {
        String context = "skill " + skillEn.id() + " ranks";
        SyncValidator.assertSameIds(skillEn.ranks(), skillEs.ranks(), SkillRankDto::id, context);
        Map<Integer, SkillRankDto> esById = skillEs.ranks().stream()
                .collect(Collectors.toMap(SkillRankDto::id, Function.identity()));

        return skillEn.ranks().stream().map(rankEn -> {
            SkillRankDto rankEs = esById.get(rankEn.id());
            String rankContext = "skillRank " + rankEn.id();
            if (rankEn.skill() == null || rankEn.skill().id() != skillEn.id()) {
                throw new SyncException("Rango " + rankEn.id() + " sin habilidad padre válida");
            }
            SyncValidator.assertSameValue(rankEn.level(), rankEs.level(), "level", rankContext);
            SyncValidator.assertSameValue(rankEn.setPiecesRequired(), rankEs.setPiecesRequired(),
                    "setPiecesRequired", rankContext);
            return new SkillRankWrite(
                    rankEn.id(),
                    skillEn.id(),
                    rankEn.level(),
                    rankEn.setPiecesRequired(),
                    rankEs.name(),
                    rankEn.name()
            );
        }).toList();
    }
}
