package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.config.DatabaseConnectionProvider;
import com.gestorarmadurasmh.dao.exception.DaoException;
import com.gestorarmadurasmh.domain.enums.Language;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;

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
}
