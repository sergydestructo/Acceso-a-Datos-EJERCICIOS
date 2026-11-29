package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.api.dto.ArmorDto;
import com.gestorarmadurasmh.api.dto.CraftingCostDto;
import com.gestorarmadurasmh.api.dto.SkillRankDto;
import com.gestorarmadurasmh.domain.enums.ArmorKind;
import com.gestorarmadurasmh.domain.enums.Rank;
import com.gestorarmadurasmh.sync.model.ArmorPieceWrite;
import com.gestorarmadurasmh.sync.model.MaterialWrite;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

/**
 * Importador de piezas de armadura con slots, habilidades y materiales.
 */
public class ArmorPieceImporter implements SyncImporter<ArmorDto> {

    @Override
    public Endpoint endpoint() {
        return Endpoint.ARMOR;
    }

    @Override
    public void importAll(List<ArmorDto> en, List<ArmorDto> es, SyncDao dao) {
        SyncValidator.assertSameIds(en, es, ArmorDto::id, endpoint().name());
        Map<Integer, ArmorDto> esById = es.stream()
                .collect(Collectors.toMap(ArmorDto::id, Function.identity()));

        en.forEach(pieceEn -> {
            ArmorDto pieceEs = esById.get(pieceEn.id());
            String context = "armorPiece " + pieceEn.id();
            ArmorKind kind = SyncValidator.requireEnum(ArmorKind.class, pieceEn.kind(), "armor.kind");
            Rank rank = SyncValidator.requireEnum(Rank.class, pieceEn.rank(), "armor.rank");

            SyncValidator.assertSameValue(setId(pieceEn), setId(pieceEs), "armorSet", context);
            SyncValidator.assertSameValue(pieceEn.kind(), pieceEs.kind(), "kind", context);
            SyncValidator.assertSameValue(pieceEn.rank(), pieceEs.rank(), "rank", context);
            SyncValidator.assertSameValue(pieceEn.rarity(), pieceEs.rarity(), "rarity", context);
            SyncValidator.assertSameValue(pieceEn.defense().base(), pieceEs.defense().base(),
                    "defense.base", context);
            SyncValidator.assertSameValue(pieceEn.defense().max(), pieceEs.defense().max(),
                    "defense.max", context);
            SyncValidator.assertSameValue(pieceEn.resistances(), pieceEs.resistances(),
                    "resistances", context);
            SyncValidator.assertSameValue(pieceEn.slots(), pieceEs.slots(), "slots", context);
            SyncValidator.assertSameValue(zenny(pieceEn), zenny(pieceEs), "zennyCost", context);
            SyncValidator.assertSameIds(pieceEn.skills(), pieceEs.skills(),
                    skill -> skill.id(), context + " skills");

            pieceEn.slots().forEach(slot -> {
                if (slot == null || slot <= 0) {
                    throw new SyncException("Nivel de ranura no válido en " + context + ": " + slot);
                }
            });

            String nameEs = SyncValidator.requireName(pieceEs.name(), pieceEn.name(), "armorPiece", pieceEn.id());
            String nameEn = SyncValidator.requireName(pieceEn.name(), pieceEs.name(), "armorPiece", pieceEn.id());

            dao.writeArmorPiece(new ArmorPieceWrite(
                    pieceEn.id(),
                    setId(pieceEn),
                    kind.name().toLowerCase(Locale.ROOT),
                    rank.name().toLowerCase(Locale.ROOT),
                    pieceEn.rarity(),
                    pieceEn.defense().base(),
                    pieceEn.defense().max(),
                    pieceEn.resistances().fire(),
                    pieceEn.resistances().water(),
                    pieceEn.resistances().ice(),
                    pieceEn.resistances().thunder(),
                    pieceEn.resistances().dragon(),
                    zenny(pieceEn),
                    nameEs,
                    nameEn,
                    pieceEn.slots(),
                    SyncValidator.toIds(pieceEn.skills(), SkillRankDto::id, "armor.skills"),
                    materials(pieceEn, pieceEs, context)
            ));
        });
    }

    private Integer setId(ArmorDto piece) {
        return piece.armorSet() == null ? null : piece.armorSet().id();
    }

    private Integer zenny(ArmorDto piece) {
        return piece.crafting() == null ? null : piece.crafting().zennyCost();
    }

    private List<MaterialWrite> materials(ArmorDto pieceEn, ArmorDto pieceEs, String context) {
        List<CraftingCostDto> costsEn = pieceEn.crafting() == null
                ? List.of() : pieceEn.crafting().materials();
        List<CraftingCostDto> costsEs = pieceEs.crafting() == null
                ? List.of() : pieceEs.crafting().materials();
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
