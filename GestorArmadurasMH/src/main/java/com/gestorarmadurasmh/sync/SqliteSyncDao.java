package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.config.DatabaseConnectionProvider;
import com.gestorarmadurasmh.dao.exception.DaoException;
import com.gestorarmadurasmh.domain.enums.Language;
import com.gestorarmadurasmh.sync.model.ArmorPieceWrite;
import com.gestorarmadurasmh.sync.model.ArmorSetWrite;
import com.gestorarmadurasmh.sync.model.BonusWrite;
import com.gestorarmadurasmh.sync.model.CharmRankWrite;
import com.gestorarmadurasmh.sync.model.CharmWrite;
import com.gestorarmadurasmh.sync.model.ItemWrite;
import com.gestorarmadurasmh.sync.model.MaterialWrite;
import com.gestorarmadurasmh.sync.model.SkillRankWrite;
import com.gestorarmadurasmh.sync.model.SkillWrite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Implementación SQLite de {@link SyncDao}.
 *
 * <p>Mantiene la conexión transaccional en un {@code ThreadLocal} para que todas las
 * operaciones del DAO dentro de {@link #runInTransaction(Runnable)} compartan la misma
 * transacción. Está pensado para un único hilo de sincronización.</p>
 */
public class SqliteSyncDao implements SyncDao {

    private static final String SELECT_STATE = """
            SELECT endpoint, lang, last_sync_at, status, source_version, message
            FROM sync_metadata
            WHERE endpoint = ? AND lang = ?
            """;

    private static final String UPSERT_STATE = """
            INSERT INTO sync_metadata (endpoint, lang, last_sync_at, status, source_version, message)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT(endpoint, lang) DO UPDATE SET
                last_sync_at = excluded.last_sync_at,
                status = excluded.status,
                source_version = excluded.source_version,
                message = excluded.message
            """;

    private static final String UPSERT_SKILL = """
            INSERT INTO skill (id, game_id, kind, icon_id, icon_kind)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                game_id = excluded.game_id,
                kind = excluded.kind,
                icon_id = excluded.icon_id,
                icon_kind = excluded.icon_kind
            """;

    private static final String UPSERT_SKILL_I18N = """
            INSERT INTO skill_i18n (skill_id, lang, name, description)
            VALUES (?, ?, ?, ?)
            ON CONFLICT(skill_id, lang) DO UPDATE SET
                name = excluded.name,
                description = excluded.description
            """;

    private static final String UPSERT_SKILL_RANK = """
            INSERT INTO skill_rank (id, skill_id, level, set_pieces_required)
            VALUES (?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                skill_id = excluded.skill_id,
                level = excluded.level,
                set_pieces_required = excluded.set_pieces_required
            """;

    private static final String UPSERT_SKILL_RANK_I18N = """
            INSERT INTO skill_rank_i18n (skill_rank_id, lang, name, description)
            VALUES (?, ?, ?, ?)
            ON CONFLICT(skill_rank_id, lang) DO UPDATE SET
                name = excluded.name,
                description = excluded.description
            """;

    private static final String UPSERT_ITEM = """
            INSERT INTO item (id, game_id, rarity, value, carry_limit,
                              icon_id, icon_kind, icon_color_id, icon_color)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                game_id = excluded.game_id,
                rarity = excluded.rarity,
                value = excluded.value,
                carry_limit = excluded.carry_limit,
                icon_id = excluded.icon_id,
                icon_kind = excluded.icon_kind,
                icon_color_id = excluded.icon_color_id,
                icon_color = excluded.icon_color
            """;

    private static final String UPSERT_ITEM_I18N = """
            INSERT INTO item_i18n (item_id, lang, name, description)
            VALUES (?, ?, ?, ?)
            ON CONFLICT(item_id, lang) DO UPDATE SET
                name = excluded.name,
                description = excluded.description
            """;

    private static final String UPSERT_ARMOR_SET = """
            INSERT INTO armor_set (id, game_id)
            VALUES (?, ?)
            ON CONFLICT(id) DO UPDATE SET game_id = excluded.game_id
            """;

    private static final String UPSERT_ARMOR_SET_I18N = """
            INSERT INTO armor_set_i18n (armor_set_id, lang, name)
            VALUES (?, ?, ?)
            ON CONFLICT(armor_set_id, lang) DO UPDATE SET name = excluded.name
            """;

    private static final String UPSERT_ARMOR_PIECE = """
            INSERT INTO armor_piece (id, armor_set_id, kind, rank, rarity,
                                     defense_base, defense_max, resist_fire, resist_water,
                                     resist_ice, resist_thunder, resist_dragon, crafting_zenny)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                armor_set_id = excluded.armor_set_id,
                kind = excluded.kind,
                rank = excluded.rank,
                rarity = excluded.rarity,
                defense_base = excluded.defense_base,
                defense_max = excluded.defense_max,
                resist_fire = excluded.resist_fire,
                resist_water = excluded.resist_water,
                resist_ice = excluded.resist_ice,
                resist_thunder = excluded.resist_thunder,
                resist_dragon = excluded.resist_dragon,
                crafting_zenny = excluded.crafting_zenny
            """;

    private static final String UPSERT_ARMOR_PIECE_I18N = """
            INSERT INTO armor_piece_i18n (armor_piece_id, lang, name, description)
            VALUES (?, ?, ?, ?)
            ON CONFLICT(armor_piece_id, lang) DO UPDATE SET
                name = excluded.name,
                description = excluded.description
            """;

    private static final String DELETE_ARMOR_SLOTS = "DELETE FROM armor_piece_slot WHERE armor_piece_id = ?";
    private static final String INSERT_ARMOR_SLOT =
            "INSERT INTO armor_piece_slot (armor_piece_id, slot_index, slot_level) VALUES (?, ?, ?)";
    private static final String DELETE_ARMOR_SKILLS = "DELETE FROM armor_piece_skill WHERE armor_piece_id = ?";
    private static final String INSERT_ARMOR_SKILL =
            "INSERT INTO armor_piece_skill (armor_piece_id, skill_rank_id) VALUES (?, ?)";
    private static final String DELETE_ARMOR_MATERIALS =
            "DELETE FROM armor_crafting_material WHERE armor_piece_id = ?";
    private static final String INSERT_ARMOR_MATERIAL =
            "INSERT INTO armor_crafting_material (armor_piece_id, item_id, quantity) VALUES (?, ?, ?)";

    private static final String UPSERT_CHARM = """
            INSERT INTO charm (id, game_id, randomized)
            VALUES (?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                game_id = excluded.game_id,
                randomized = excluded.randomized
            """;

    private static final String UPSERT_CHARM_RANK = """
            INSERT INTO charm_rank (id, charm_id, level, rarity, craftable, crafting_zenny)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                charm_id = excluded.charm_id,
                level = excluded.level,
                rarity = excluded.rarity,
                craftable = excluded.craftable,
                crafting_zenny = excluded.crafting_zenny
            """;

    private static final String UPSERT_CHARM_RANK_I18N = """
            INSERT INTO charm_rank_i18n (charm_rank_id, lang, name, description)
            VALUES (?, ?, ?, ?)
            ON CONFLICT(charm_rank_id, lang) DO UPDATE SET
                name = excluded.name,
                description = excluded.description
            """;

    private static final String DELETE_CHARM_SKILLS = "DELETE FROM charm_rank_skill WHERE charm_rank_id = ?";
    private static final String INSERT_CHARM_SKILL =
            "INSERT INTO charm_rank_skill (charm_rank_id, skill_rank_id) VALUES (?, ?)";
    private static final String DELETE_CHARM_MATERIALS =
            "DELETE FROM charm_rank_crafting_material WHERE charm_rank_id = ?";
    private static final String INSERT_CHARM_MATERIAL =
            "INSERT INTO charm_rank_crafting_material (charm_rank_id, item_id, quantity) VALUES (?, ?, ?)";

    private static final String DELETE_BONUSES = "DELETE FROM armor_set_bonus WHERE armor_set_id = ?";
    private static final String INSERT_BONUS = """
            INSERT INTO armor_set_bonus (armor_set_id, bonus_kind, required_pieces, skill_id, skill_rank_id)
            VALUES (?, ?, ?, ?, ?)
            """;

    private final DatabaseConnectionProvider connectionProvider;
    private final ThreadLocal<Connection> transactionConnection = new ThreadLocal<>();

    /**
     * Crea el DAO con el proveedor de conexiones configurado.
     *
     * @param connectionProvider proveedor de conexiones SQLite
     */
    public SqliteSyncDao(DatabaseConnectionProvider connectionProvider) {
        if (connectionProvider == null) {
            throw new IllegalArgumentException("connectionProvider no puede ser null");
        }
        this.connectionProvider = connectionProvider;
    }

    @Override
    public Optional<SyncState> findState(Endpoint endpoint, Language language) {
        requireEndpointLanguage(endpoint, language);
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT_STATE)) {
                statement.setString(1, endpoint.metadataKey());
                statement.setString(2, language.getCode());
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        return Optional.of(mapState(resultSet, endpoint, language));
                    }
                    return Optional.empty();
                }
            }
        });
    }

    @Override
    public void markRunning(Endpoint endpoint, Language language, String sourceVersion) {
        updateState(endpoint, language, SyncStatus.RUNNING, sourceVersion, null);
    }

    @Override
    public void markSuccess(Endpoint endpoint, Language language, String sourceVersion, String message) {
        updateState(endpoint, language, SyncStatus.SUCCESS, sourceVersion, message);
    }

    @Override
    public void markFailed(Endpoint endpoint, Language language, String sourceVersion, String message) {
        updateState(endpoint, language, SyncStatus.FAILED, sourceVersion, message);
    }

    @Override
    public void runInTransaction(Runnable work) {
        if (work == null) {
            throw new IllegalArgumentException("work no puede ser null");
        }
        if (transactionConnection.get() != null) {
            throw new SyncException("Ya hay una transacción activa en este hilo");
        }
        try (Connection connection = connectionProvider.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            transactionConnection.set(connection);
            Throwable pending = null;
            try {
                connection.setAutoCommit(false);
                work.run();
                connection.commit();
            } catch (RuntimeException | Error | SQLException e) {
                pending = e;
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            } finally {
                transactionConnection.remove();
                try {
                    connection.setAutoCommit(originalAutoCommit);
                } catch (SQLException restoreError) {
                    if (pending != null) {
                        pending.addSuppressed(restoreError);
                    } else {
                        throw new DaoException("No se pudo restaurar auto-commit tras la transacción", restoreError);
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Error al gestionar la transacción de sincronización", e);
        }
    }

    @Override
    public void writeSkill(SkillWrite skill) {
        execute(UPSERT_SKILL, statement -> {
            statement.setInt(1, skill.id());
            setNullableInt(statement, 2, skill.gameId());
            statement.setString(3, skill.kind());
            setNullableInt(statement, 4, skill.iconId());
            statement.setString(5, skill.iconKind());
        });
        writeSimpleI18n(UPSERT_SKILL_I18N, skill.id(), skill.nameEs(), skill.nameEn(), true);
        for (SkillRankWrite rank : skill.ranks()) {
            execute(UPSERT_SKILL_RANK, statement -> {
                statement.setInt(1, rank.id());
                statement.setInt(2, rank.skillId());
                statement.setInt(3, rank.level());
                setNullableInt(statement, 4, rank.setPiecesRequired());
            });
            writeSimpleI18n(UPSERT_SKILL_RANK_I18N, rank.id(), rank.nameEs(), rank.nameEn(), true);
        }
    }

    @Override
    public void writeItem(ItemWrite item) {
        execute(UPSERT_ITEM, statement -> {
            statement.setInt(1, item.id());
            setNullableInt(statement, 2, item.gameId());
            statement.setInt(3, item.rarity());
            statement.setInt(4, item.value());
            statement.setInt(5, item.carryLimit());
            setNullableInt(statement, 6, item.iconId());
            statement.setString(7, item.iconKind());
            setNullableInt(statement, 8, item.iconColorId());
            statement.setString(9, item.iconColor());
        });
        writeSimpleI18n(UPSERT_ITEM_I18N, item.id(), item.nameEs(), item.nameEn(), false);
    }

    @Override
    public void writeArmorSet(ArmorSetWrite armorSet) {
        execute(UPSERT_ARMOR_SET, statement -> {
            statement.setInt(1, armorSet.id());
            setNullableInt(statement, 2, armorSet.gameId());
        });
        execute(UPSERT_ARMOR_SET_I18N, statement -> {
            statement.setInt(1, armorSet.id());
            statement.setString(2, Language.ES.getCode());
            statement.setString(3, armorSet.nameEs());
        });
        execute(UPSERT_ARMOR_SET_I18N, statement -> {
            statement.setInt(1, armorSet.id());
            statement.setString(2, Language.EN.getCode());
            statement.setString(3, armorSet.nameEn());
        });
    }

    @Override
    public void writeArmorPiece(ArmorPieceWrite armorPiece) {
        execute(UPSERT_ARMOR_PIECE, statement -> {
            statement.setInt(1, armorPiece.id());
            setNullableInt(statement, 2, armorPiece.armorSetId());
            statement.setString(3, armorPiece.kind());
            statement.setString(4, armorPiece.rank());
            statement.setInt(5, armorPiece.rarity());
            statement.setInt(6, armorPiece.defenseBase());
            statement.setInt(7, armorPiece.defenseMax());
            statement.setInt(8, armorPiece.resistFire());
            statement.setInt(9, armorPiece.resistWater());
            statement.setInt(10, armorPiece.resistIce());
            statement.setInt(11, armorPiece.resistThunder());
            statement.setInt(12, armorPiece.resistDragon());
            setNullableInt(statement, 13, armorPiece.craftingZenny());
        });
        writeSimpleI18n(UPSERT_ARMOR_PIECE_I18N, armorPiece.id(),
                armorPiece.nameEs(), armorPiece.nameEn(), false);
        execute(DELETE_ARMOR_SLOTS, statement -> statement.setInt(1, armorPiece.id()));
        IntStream.range(0, armorPiece.slots().size()).forEach(index -> execute(INSERT_ARMOR_SLOT, statement -> {
            statement.setInt(1, armorPiece.id());
            statement.setInt(2, index);
            statement.setInt(3, armorPiece.slots().get(index));
        }));
        execute(DELETE_ARMOR_SKILLS, statement -> statement.setInt(1, armorPiece.id()));
        armorPiece.skillRankIds().forEach(skillRankId -> execute(INSERT_ARMOR_SKILL, statement -> {
            statement.setInt(1, armorPiece.id());
            statement.setInt(2, skillRankId);
        }));
        execute(DELETE_ARMOR_MATERIALS, statement -> statement.setInt(1, armorPiece.id()));
        armorPiece.materials().forEach(material -> writeMaterial(
                INSERT_ARMOR_MATERIAL, armorPiece.id(), material));
    }

    @Override
    public void writeCharm(CharmWrite charm) {
        execute(UPSERT_CHARM, statement -> {
            statement.setInt(1, charm.id());
            setNullableInt(statement, 2, charm.gameId());
            statement.setInt(3, charm.randomized() ? 1 : 0);
        });
        for (CharmRankWrite rank : charm.ranks()) {
            execute(UPSERT_CHARM_RANK, statement -> {
                statement.setInt(1, rank.id());
                statement.setInt(2, rank.charmId());
                statement.setInt(3, rank.level());
                statement.setInt(4, rank.rarity());
                statement.setInt(5, rank.craftable() ? 1 : 0);
                setNullableInt(statement, 6, rank.craftingZenny());
            });
            writeSimpleI18n(UPSERT_CHARM_RANK_I18N, rank.id(), rank.nameEs(), rank.nameEn(), false);
            execute(DELETE_CHARM_SKILLS, statement -> statement.setInt(1, rank.id()));
            rank.skillRankIds().forEach(skillRankId -> execute(INSERT_CHARM_SKILL, statement -> {
                statement.setInt(1, rank.id());
                statement.setInt(2, skillRankId);
            }));
            execute(DELETE_CHARM_MATERIALS, statement -> statement.setInt(1, rank.id()));
            rank.materials().forEach(material -> writeMaterial(INSERT_CHARM_MATERIAL, rank.id(), material));
        }
    }

    @Override
    public void replaceBonuses(int armorSetId, List<BonusWrite> bonuses) {
        execute(DELETE_BONUSES, statement -> statement.setInt(1, armorSetId));
        for (BonusWrite bonus : bonuses) {
            if (bonus.armorSetId() != armorSetId) {
                throw new SyncException("Bonificación del conjunto " + bonus.armorSetId()
                        + " intentada al reemplazar el conjunto " + armorSetId);
            }
            execute(INSERT_BONUS, statement -> {
                statement.setInt(1, bonus.armorSetId());
                statement.setString(2, bonus.bonusKind());
                statement.setInt(3, bonus.requiredPieces());
                statement.setInt(4, bonus.skillId());
                statement.setInt(5, bonus.skillRankId());
            });
        }
    }

    private void writeSimpleI18n(String sql, int parentId, String nameEs, String nameEn,
                                 boolean descriptionRequired) {
        execute(sql, statement -> {
            statement.setInt(1, parentId);
            statement.setString(2, Language.ES.getCode());
            statement.setString(3, nameEs);
            statement.setString(4, descriptionRequired ? "" : null);
        });
        execute(sql, statement -> {
            statement.setInt(1, parentId);
            statement.setString(2, Language.EN.getCode());
            statement.setString(3, nameEn);
            statement.setString(4, descriptionRequired ? "" : null);
        });
    }

    private void writeMaterial(String sql, int parentId, MaterialWrite material) {
        execute(sql, statement -> {
            statement.setInt(1, parentId);
            statement.setInt(2, material.itemId());
            statement.setInt(3, material.quantity());
        });
    }

    private void execute(String sql, SqlBinder binder) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                binder.bind(statement);
                statement.executeUpdate();
                return null;
            }
        });
    }

    private void setNullableInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setInt(index, value);
        }
    }

    private void updateState(Endpoint endpoint, Language language, SyncStatus status,
                             String sourceVersion, String message) {
        requireEndpointLanguage(endpoint, language);
        if (status == null) {
            throw new IllegalArgumentException("status no puede ser null");
        }
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(UPSERT_STATE)) {
                statement.setString(1, endpoint.metadataKey());
                statement.setString(2, language.getCode());
                statement.setString(3, Instant.now().toString());
                statement.setString(4, status.getCode());
                statement.setString(5, sourceVersion);
                statement.setString(6, message);
                statement.executeUpdate();
                return null;
            }
        });
    }

    private SyncState mapState(ResultSet resultSet, Endpoint endpoint, Language language) throws SQLException {
        try {
            SyncStatus status = SyncStatus.fromCode(resultSet.getString("status"));
            return new SyncState(
                    endpoint,
                    language,
                    status,
                    resultSet.getString("source_version"),
                    resultSet.getString("last_sync_at"),
                    resultSet.getString("message")
            );
        } catch (IllegalArgumentException e) {
            throw new DaoException("Estado de sincronización no válido en sync_metadata", e);
        }
    }

    private <T> T withConnection(SqlFunction<Connection, T> action) {
        Connection active = transactionConnection.get();
        if (active != null) {
            return apply(action, active);
        }
        try (Connection connection = connectionProvider.getConnection()) {
            return apply(action, connection);
        } catch (SQLException e) {
            throw new DaoException("Error al cerrar la conexión de sync_metadata", e);
        }
    }

    private <T> T apply(SqlFunction<Connection, T> action, Connection connection) {
        try {
            return action.apply(connection);
        } catch (SQLException e) {
            throw new DaoException("Error al acceder a sync_metadata", e);
        }
    }

    private void requireEndpointLanguage(Endpoint endpoint, Language language) {
        if (endpoint == null) {
            throw new IllegalArgumentException("endpoint no puede ser null");
        }
        if (language == null) {
            throw new IllegalArgumentException("language no puede ser null");
        }
    }

    @FunctionalInterface
    private interface SqlFunction<T, R> {
        R apply(T value) throws SQLException;
    }

    @FunctionalInterface
    private interface SqlBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }
}
