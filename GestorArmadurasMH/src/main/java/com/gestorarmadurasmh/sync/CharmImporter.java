package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.api.dto.CharmDto;
import com.gestorarmadurasmh.api.dto.CharmRankDto;
import com.gestorarmadurasmh.api.dto.CraftingCostDto;
import com.gestorarmadurasmh.api.dto.SkillRankDto;
import com.gestorarmadurasmh.sync.model.CharmRankWrite;
import com.gestorarmadurasmh.sync.model.CharmWrite;
import com.gestorarmadurasmh.sync.model.MaterialWrite;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

/**
 * Importador de amuletos, sus rangos, habilidades y materiales.
 */
public class CharmImporter implements SyncImporter<CharmDto> {

    @Override
    public Endpoint endpoint() {
        return Endpoint.CHARMS;
    }

    @Override
    public void importAll(List<CharmDto> en, List<CharmDto> es, SyncDao dao) {
        SyncValidator.assertSameIds(en, es, CharmDto::id, endpoint().name());
        Map<Integer, CharmDto> esById = es.stream()
                .collect(Collectors.toMap(CharmDto::id, Function.identity()));

        en.forEach(charmEn -> {
            CharmDto charmEs = esById.get(charmEn.id());
            String context = "charm " + charmEn.id();
            SyncValidator.assertSameValue(charmEn.gameId(), charmEs.gameId(), "gameId", context);
            SyncValidator.assertSameValue(charmEn.randomized(), charmEs.randomized(), "random", context);

            dao.writeCharm(new CharmWrite(
                    charmEn.id(),
                    charmEn.gameId(),
                    charmEn.randomized(),
                    ranks(charmEn, charmEs, context)
            ));
        });
    }

    private List<CharmRankWrite> ranks(CharmDto charmEn, CharmDto charmEs, String charmContext) {
        String context = charmContext + " ranks";
        SyncValidator.assertSameIds(charmEn.ranks(), charmEs.ranks(), CharmRankDto::id, context);
        Map<Integer, CharmRankDto> esById = charmEs.ranks().stream()
                .collect(Collectors.toMap(CharmRankDto::id, Function.identity()));

        return charmEn.ranks().stream().map(rankEn -> {
            CharmRankDto rankEs = esById.get(rankEn.id());
            String rankContext = "charmRank " + rankEn.id();
            if (rankEn.charm() == null || rankEn.charm().id() != charmEn.id()) {
                throw new SyncException("Rango " + rankEn.id() + " sin amuleto padre válido");
            }
            SyncValidator.assertSameValue(rankEn.level(), rankEs.level(), "level", rankContext);
            SyncValidator.assertSameValue(rankEn.rarity(), rankEs.rarity(), "rarity", rankContext);
            SyncValidator.assertSameValue(craftable(rankEn), craftable(rankEs), "craftable", rankContext);
            SyncValidator.assertSameValue(zenny(rankEn), zenny(rankEs), "zennyCost", rankContext);
            SyncValidator.assertSameIds(rankEn.skills(), rankEs.skills(),
                    skill -> skill.id(), rankContext + " skills");
            String nameEs = SyncValidator.requireName(rankEs.name(), rankEn.name(), "charmRank", rankEn.id());
            String nameEn = SyncValidator.requireName(rankEn.name(), rankEs.name(), "charmRank", rankEn.id());

            return new CharmRankWrite(
                    rankEn.id(),
                    charmEn.id(),
                    rankEn.level(),
                    rankEn.rarity(),
                    craftable(rankEn),
                    zenny(rankEn),
                    nameEs,
                    nameEn,
                    SyncValidator.toIds(rankEn.skills(), SkillRankDto::id, "charm.skills"),
                    materials(rankEn, rankEs, rankContext)
            );
        }).toList();
    }

    private boolean craftable(CharmRankDto rank) {
        return rank.crafting() != null && rank.crafting().craftable();
    }

    private Integer zenny(CharmRankDto rank) {
        return rank.crafting() == null ? null : rank.crafting().zennyCost();
    }

    private List<MaterialWrite> materials(CharmRankDto rankEn, CharmRankDto rankEs, String context) {
        List<CraftingCostDto> costsEn = rankEn.crafting() == null
                ? List.of() : rankEn.crafting().materials();
        List<CraftingCostDto> costsEs = rankEs.crafting() == null
                ? List.of() : rankEs.crafting().materials();
        ToIntFunction<CraftingCostDto> itemId = cost -> {
            if (cost.item() == null) {
                throw new SyncException("Material sin objeto en " + context);
            }
            return cost.item().id();
        };
        SyncValidator.assertSameIds(costsEn, costsEs, itemId, context + " materials");
        SyncValidator.assertSameValue(quantities(costsEn, itemId, context),
                quantities(costsEs, itemId, context), "materials", context);
        return SyncValidator.toMaterials(costsEn, context);
    }

    private Map<Integer, Integer> quantities(List<CraftingCostDto> costs,
                                             ToIntFunction<CraftingCostDto> itemId,
                                             String context) {
        return costs.stream().collect(Collectors.toMap(
                cost -> itemId.applyAsInt(cost),
                CraftingCostDto::quantity,
                (first, second) -> {
                    throw new SyncException("Material duplicado en " + context);
                }));
    }
}
