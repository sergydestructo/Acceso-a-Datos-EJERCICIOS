package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.api.dto.CraftingCostDto;
import com.gestorarmadurasmh.api.dto.IdDto;
import com.gestorarmadurasmh.domain.enums.ArmorKind;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SyncValidatorTest {

    @Test
    @DisplayName("assertSameIds acepta conjuntos iguales con otro orden")
    void assertSameIdsAcceptsSameIdsInDifferentOrder() {
        assertDoesNotThrow(() -> SyncValidator.assertSameIds(
                List.of(2, 1), List.of(1, 2), value -> value, "TEST"));
    }

    @Test
    @DisplayName("assertSameIds informa de los ids ausentes en cada idioma")
    void assertSameIdsReportsMissingIds() {
        SyncException error = assertThrows(SyncException.class, () -> SyncValidator.assertSameIds(
                List.of(1, 2), List.of(1, 3), value -> value, "skills"));

        assertTrue(error.getMessage().contains("faltan en es=[2]"), error.getMessage());
        assertTrue(error.getMessage().contains("faltan en en=[3]"), error.getMessage());
    }

    @Test
    @DisplayName("assertSameValue rechaza campos estructurales distintos")
    void assertSameValueRejectsMismatch() {
        SyncException error = assertThrows(SyncException.class,
                () -> SyncValidator.assertSameValue(10, 11, "gameId", "item 5"));

        assertTrue(error.getMessage().contains("gameId"), error.getMessage());
        assertTrue(error.getMessage().contains("item 5"), error.getMessage());
    }

    @Test
    @DisplayName("requireName usa el inglés cuando falta el nombre localizado")
    void requireNameFallsBackToEnglish() {
        assertEquals("Attack Boost", SyncValidator.requireName(null, "Attack Boost", "skill", 1));
        assertEquals("Attack Boost", SyncValidator.requireName("  ", "Attack Boost", "skill", 1));
    }

    @Test
    @DisplayName("requireName falla si no hay nombre en ningún idioma")
    void requireNameRejectsMissingNames() {
        SyncException error = assertThrows(SyncException.class,
                () -> SyncValidator.requireName("", null, "skill", 42));

        assertTrue(error.getMessage().contains("id 42"), error.getMessage());
    }

    @Test
    @DisplayName("requireEnum normaliza minúsculas y rechaza valores desconocidos")
    void requireEnumNormalizesAndRejects() {
        assertEquals(ArmorKind.HEAD, SyncValidator.requireEnum(ArmorKind.class, " head ", "kind"));
        SyncException error = assertThrows(SyncException.class,
                () -> SyncValidator.requireEnum(ArmorKind.class, "cape", "kind"));

        assertTrue(error.getMessage().contains("cape"), error.getMessage());
    }

    @Test
    @DisplayName("toMaterials convierte costes y valida referencias y cantidades")
    void toMaterialsConvertsAndValidates() {
        var materials = SyncValidator.toMaterials(
                List.of(new CraftingCostDto(new IdDto(5), 2)), "armor 7");

        assertEquals(1, materials.size());
        assertEquals(5, materials.get(0).itemId());
        assertEquals(2, materials.get(0).quantity());

        assertThrows(SyncException.class, () -> SyncValidator.toMaterials(
                List.of(new CraftingCostDto(new IdDto(5), 0)), "armor 7"));
        assertThrows(SyncException.class, () -> SyncValidator.toMaterials(
                List.of(new CraftingCostDto(null, 1)), "armor 7"));
    }

    @Test
    @DisplayName("toIds rechaza referencias null")
    void toIdsRejectsNullReferences() {
        assertEquals(List.of(1, 2), SyncValidator.toIds(
                List.of(new IdDto(1), new IdDto(2)), IdDto::id, "skills"));

        SyncException error = assertThrows(SyncException.class, () -> SyncValidator.toIds(
                Arrays.asList(new IdDto(1), null), IdDto::id, "skills"));

        assertTrue(error.getMessage().contains("skills"), error.getMessage());
    }
}
