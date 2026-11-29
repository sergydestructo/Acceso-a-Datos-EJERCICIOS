package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.api.dto.ArmorSetDto;
import com.gestorarmadurasmh.sync.model.ArmorSetWrite;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Importador de conjuntos de armadura; las piezas se importan desde {@code /armor}.
 */
public class ArmorSetImporter implements SyncImporter<ArmorSetDto> {

    @Override
    public Endpoint endpoint() {
        return Endpoint.ARMOR_SETS;
    }

    @Override
    public void importAll(List<ArmorSetDto> en, List<ArmorSetDto> es, SyncDao dao) {
        SyncValidator.assertSameIds(en, es, ArmorSetDto::id, endpoint().name());
        Map<Integer, ArmorSetDto> esById = es.stream()
                .collect(Collectors.toMap(ArmorSetDto::id, Function.identity()));

        en.forEach(setEn -> {
            ArmorSetDto setEs = esById.get(setEn.id());
            String context = "armorSet " + setEn.id();
            SyncValidator.assertSameValue(setEn.gameId(), setEs.gameId(), "gameId", context);
            String nameEs = SyncValidator.requireName(setEs.name(), setEn.name(), "armorSet", setEn.id());
            String nameEn = SyncValidator.requireName(setEn.name(), setEs.name(), "armorSet", setEn.id());
            dao.writeArmorSet(new ArmorSetWrite(setEn.id(), setEn.gameId(), nameEs, nameEn));
        });
    }
}
