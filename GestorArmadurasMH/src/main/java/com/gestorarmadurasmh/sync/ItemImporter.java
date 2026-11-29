package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.api.dto.ItemDto;
import com.gestorarmadurasmh.sync.model.ItemWrite;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Importador de objetos y materiales.
 */
public class ItemImporter implements SyncImporter<ItemDto> {

    @Override
    public Endpoint endpoint() {
        return Endpoint.ITEMS;
    }

    @Override
    public void importAll(List<ItemDto> en, List<ItemDto> es, SyncDao dao) {
        SyncValidator.assertSameIds(en, es, ItemDto::id, endpoint().name());
        Map<Integer, ItemDto> esById = es.stream()
                .collect(Collectors.toMap(ItemDto::id, Function.identity()));

        en.forEach(itemEn -> {
            ItemDto itemEs = esById.get(itemEn.id());
            String context = "item " + itemEn.id();
            SyncValidator.assertSameValue(itemEn.gameId(), itemEs.gameId(), "gameId", context);
            SyncValidator.assertSameValue(itemEn.rarity(), itemEs.rarity(), "rarity", context);
            SyncValidator.assertSameValue(itemEn.value(), itemEs.value(), "value", context);
            SyncValidator.assertSameValue(itemEn.carryLimit(), itemEs.carryLimit(), "carryLimit", context);
            String nameEs = SyncValidator.requireName(itemEs.name(), itemEn.name(), "item", itemEn.id());
            String nameEn = SyncValidator.requireName(itemEn.name(), itemEs.name(), "item", itemEn.id());

            dao.writeItem(new ItemWrite(
                    itemEn.id(),
                    itemEn.gameId(),
                    itemEn.rarity(),
                    itemEn.value(),
                    itemEn.carryLimit(),
                    itemEn.icon() == null ? null : itemEn.icon().id(),
                    itemEn.icon() == null ? null : itemEn.icon().kind(),
                    itemEn.icon() == null ? null : itemEn.icon().colorId(),
                    itemEn.icon() == null ? null : itemEn.icon().color(),
                    nameEs,
                    nameEn
            ));
        });
    }
}
