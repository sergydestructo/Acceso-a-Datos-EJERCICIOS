package com.gestorarmadurasmh.dao.sqlite;

import com.gestorarmadurasmh.config.DatabaseConnectionProvider;
import com.gestorarmadurasmh.config.DatabaseInitializer;
import com.gestorarmadurasmh.domain.enums.Language;
import com.gestorarmadurasmh.domain.model.ArmorPiece;
import com.gestorarmadurasmh.domain.model.Skill;
import com.gestorarmadurasmh.sync.Endpoint;
import com.gestorarmadurasmh.sync.SqliteSyncDao;
import com.gestorarmadurasmh.sync.SyncStatus;
import com.gestorarmadurasmh.sync.model.ArmorPieceWrite;
import com.gestorarmadurasmh.sync.model.ArmorSetWrite;
import com.gestorarmadurasmh.sync.model.ItemWrite;
import com.gestorarmadurasmh.sync.model.MaterialWrite;
import com.gestorarmadurasmh.sync.model.SkillRankWrite;
import com.gestorarmadurasmh.sync.model.SkillWrite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteDaoIntegrationTest {

    @TempDir
    Path tempDir;

    private DatabaseConnectionProvider provider;
    private SqliteSyncDao syncDao;
    private SqliteSkillDao skillDao;
    private SqliteArmorPieceDao pieceDao;

    @BeforeEach
    void setUp() {
        provider = new DatabaseConnectionProvider(tempDir.resolve("integration.sqlite"));
        new DatabaseInitializer(provider).initialize();
        syncDao = new SqliteSyncDao(provider);
        skillDao = new SqliteSkillDao(provider);
        pieceDao = new SqliteArmorPieceDao(provider);
        seedData();
    }

    @Test
    @DisplayName("las consultas localizan habilidades y usan el nombre padre en rangos sin nombre")
    void localizedSkillsUseParentNameFallback() {
        Skill spanish = skillDao.findById(1, Language.ES).orElseThrow();
        Skill english = skillDao.findById(1, Language.EN).orElseThrow();
        Skill setSkill = skillDao.findById(2, Language.ES).orElseThrow();

        assertEquals("Ataque", spanish.getName());
        assertEquals("Attack", english.getName());
        assertEquals("Ataque", spanish.getRanks().get(0).getName());
        assertEquals("Attack", english.getRanks().get(0).getName());
        assertEquals("Bonus ES", setSkill.getRanks().get(0).getName());
    }

    @Test
    @DisplayName("writeSkill actualiza en lugar de duplicar")
    void writeSkillIsIdempotent() throws SQLException {
        syncDao.writeSkill(new SkillWrite(1, 100, "armor", null, null,
                "Ataque mejorado", "Attack boosted",
                List.of(new SkillRankWrite(11, 1, 1, null, "", ""))));

        assertEquals(1, count("SELECT COUNT(*) FROM skill WHERE id = 1"));
        assertEquals(2, count("SELECT COUNT(*) FROM skill_i18n WHERE skill_id = 1"));
        assertEquals(1, count("SELECT COUNT(*) FROM skill_rank WHERE skill_id = 1"));
        assertEquals("Ataque mejorado", skillDao.findById(1, Language.ES).orElseThrow().getName());
    }

    @Test
    @DisplayName("writeArmorPiece reemplaza ranuras, habilidades y materiales")
    void writeArmorPieceReplacesRelations() {
        syncDao.writeArmorPiece(piece(List.of(3), List.of(12), List.of(new MaterialWrite(5, 4))));

        ArmorPiece updated = pieceDao.findById(10, Language.ES).orElseThrow();

        assertEquals(List.of(3), updated.getSlots());
        assertEquals(1, updated.getSkills().size());
        assertEquals(12, updated.getSkills().get(0).getId());
        assertEquals(1, updated.getCraftingMaterials().size());
        assertEquals(4, updated.getCraftingMaterials().get(0).getQuantity());
    }

    @Test
    @DisplayName("los resúmenes permiten buscar piezas por conjunto y por habilidad")
    void summariesSupportSetAndSkillSearch() {
        assertEquals(1, pieceDao.findSummariesByArmorSetId(20, Language.ES).size());
        var bySkill = pieceDao.findSummariesBySkillId(1, Language.ES);

        assertEquals(1, bySkill.size());
        assertEquals(10, bySkill.get(0).id());
        assertEquals("Yelmo", bySkill.get(0).name());
        assertTrue(pieceDao.findSummariesBySkillId(99, Language.ES).isEmpty());
    }

    @Test
    @DisplayName("runInTransaction hace rollback si falla la escritura")
    void transactionRollsBackOnFailure() throws SQLException {
        assertThrows(IllegalStateException.class, () -> syncDao.runInTransaction(() -> {
            syncDao.writeItem(new ItemWrite(6, 600, 1, 10, 10, null, null, null, null, "Extra", "Extra"));
            throw new IllegalStateException("fallo simulado");
        }));

        assertEquals(0, count("SELECT COUNT(*) FROM item WHERE id = 6"));
        syncDao.writeItem(new ItemWrite(6, 600, 1, 10, 10, null, null, null, null, "Extra", "Extra"));
        assertEquals(1, count("SELECT COUNT(*) FROM item WHERE id = 6"));
    }

    @Test
    @DisplayName("sync_metadata distingue estado, versión y ausencia de pasos")
    void syncMetadataTracksStateAndVersion() {
        assertFalse(syncDao.isUpToDate(Endpoint.SKILLS, "v1"));

        syncDao.markRunning(Endpoint.SKILLS, Language.ES, "v1");
        syncDao.markRunning(Endpoint.SKILLS, Language.EN, "v1");
        assertFalse(syncDao.isUpToDate(Endpoint.SKILLS, "v1"));

        syncDao.markSuccess(Endpoint.SKILLS, Language.ES, "v1", "ok");
        syncDao.markSuccess(Endpoint.SKILLS, Language.EN, "v1", "ok");
        assertTrue(syncDao.isUpToDate(Endpoint.SKILLS, "v1"));
        assertFalse(syncDao.isUpToDate(Endpoint.SKILLS, "v2"));

        syncDao.markFailed(Endpoint.SKILLS, Language.ES, "v1", "error");
        assertFalse(syncDao.isUpToDate(Endpoint.SKILLS, "v1"));
        assertEquals(SyncStatus.FAILED,
                syncDao.findState(Endpoint.SKILLS, Language.ES).orElseThrow().status());
        assertTrue(syncDao.findState(Endpoint.ITEMS, Language.ES).isEmpty());
    }

    private void seedData() {
        syncDao.writeSkill(new SkillWrite(1, 100, "armor", null, null,
                "Ataque", "Attack", List.of(new SkillRankWrite(11, 1, 1, null, "", ""))));
        syncDao.writeSkill(new SkillWrite(2, 200, "set", null, null,
                "Bonificación", "Bonus", List.of(new SkillRankWrite(12, 2, 1, 2, "Bonus ES", "Bonus EN"))));
        syncDao.writeItem(new ItemWrite(5, 500, 5, 100, 99, null, null, null, null, "Piel", "Hide"));
        syncDao.writeArmorSet(new ArmorSetWrite(20, 2000, "Conjunto", "Set"));
        syncDao.writeArmorPiece(piece(List.of(1, 2), List.of(11), List.of(new MaterialWrite(5, 2))));
    }

    private static ArmorPieceWrite piece(List<Integer> slots, List<Integer> skillRankIds,
                                         List<MaterialWrite> materials) {
        return new ArmorPieceWrite(10, 20, "head", "master", 8,
                70, 100, 2, 1, 0, -1, 3, 500,
                "Yelmo", "Helm", slots, skillRankIds, materials);
    }

    private int count(String sql) throws SQLException {
        try (Connection connection = provider.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getInt(1);
        }
    }
}
