package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.api.dto.ArmorSetDto;
import com.gestorarmadurasmh.api.dto.IdDto;
import com.gestorarmadurasmh.api.dto.SkillDto;
import com.gestorarmadurasmh.api.dto.SkillRankDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImporterTest {

    @Test
    @DisplayName("SkillImporter aplica fallback al inglés y conserva los rangos")
    void skillImporterAppliesEnglishFallback() {
        RecordingSyncDao dao = new RecordingSyncDao();
        List<SkillDto> en = List.of(skill(1, "Attack Boost", List.of(rank(11, 1, 1))));
        List<SkillDto> es = List.of(skill(1, null, List.of(rank(11, 1, 1))));

        new SkillImporter().importAll(en, es, dao);

        assertEquals(1, dao.skills().size());
        var written = dao.skills().get(0);
        assertEquals("Attack Boost", written.nameEs());
        assertEquals("Attack Boost", written.nameEn());
        assertEquals("armor", written.kind());
        assertEquals(1, written.ranks().size());
        assertEquals(11, written.ranks().get(0).id());
        assertNull(written.ranks().get(0).nameEs());
    }

    @Test
    @DisplayName("SkillImporter detecta ids distintos entre idiomas")
    void skillImporterRejectsDifferentIds() {
        List<SkillDto> en = List.of(skill(1, "Attack Boost", List.of()));
        List<SkillDto> es = List.of(skill(2, "Ataque", List.of()));

        SyncException error = assertThrows(SyncException.class,
                () -> new SkillImporter().importAll(en, es, new RecordingSyncDao()));

        assertTrue(error.getMessage().contains("faltan en es=[1]"), error.getMessage());
    }

    @Test
    @DisplayName("SkillImporter rechaza un rango con habilidad padre incorrecta")
    void skillImporterRejectsWrongRankParent() {
        List<SkillDto> en = List.of(skill(1, "Attack Boost", List.of(rank(11, 99, 1))));
        List<SkillDto> es = List.of(skill(1, "Ataque", List.of(rank(11, 99, 1))));

        SyncException error = assertThrows(SyncException.class,
                () -> new SkillImporter().importAll(en, es, new RecordingSyncDao()));

        assertTrue(error.getMessage().contains("padre"), error.getMessage());
    }

    @Test
    @DisplayName("ArmorSetImporter escribe el nombre localizado o el inglés")
    void armorSetImporterWritesLocalizations() {
        RecordingSyncDao dao = new RecordingSyncDao();
        List<ArmorSetDto> en = List.of(new ArmorSetDto(3, 100, "Chatterhat", null, null, List.of()));
        List<ArmorSetDto> es = List.of(new ArmorSetDto(3, 100, "Charlatán", null, null, List.of()));

        new ArmorSetImporter().importAll(en, es, dao);

        assertEquals(1, dao.armorSets().size());
        assertEquals("Charlatán", dao.armorSets().get(0).nameEs());
        assertEquals("Chatterhat", dao.armorSets().get(0).nameEn());
    }

    private static SkillDto skill(int id, String name, List<SkillRankDto> ranks) {
        return new SkillDto(id, id + 100, name, "armor", null, ranks, null);
    }

    private static SkillRankDto rank(int id, int skillId, int level) {
        return new SkillRankDto(id, new IdDto(skillId), level, null, "description", null);
    }
}
