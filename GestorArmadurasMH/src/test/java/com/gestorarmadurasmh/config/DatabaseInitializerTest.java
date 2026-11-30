package com.gestorarmadurasmh.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseInitializerTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("initialize crea las 20 tablas del esquema")
    void initializeCreatesRequiredTables() throws SQLException {
        DatabaseConnectionProvider provider = provider("schema.sqlite");

        new DatabaseInitializer(provider).initialize();

        try (Connection connection = provider.getConnection();
             ResultSet tables = connection.getMetaData().getTables(null, null, "%", new String[]{"TABLE"})) {
            int count = 0;
            while (tables.next()) {
                count++;
            }
            assertEquals(20, count);
        }
    }

    @Test
    @DisplayName("las conexiones habilitan PRAGMA foreign_keys")
    void connectionsEnableForeignKeys() throws SQLException {
        DatabaseConnectionProvider provider = provider("foreign-keys.sqlite");
        new DatabaseInitializer(provider).initialize();

        try (Connection connection = provider.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("PRAGMA foreign_keys")) {
            assertEquals(1, result.getInt(1));
        }
    }

    @Test
    @DisplayName("initialize es idempotente y conserva los datos existentes")
    void initializePreservesData() throws SQLException {
        DatabaseConnectionProvider provider = provider("idempotent.sqlite");
        DatabaseInitializer initializer = new DatabaseInitializer(provider);
        initializer.initialize();
        try (Connection connection = provider.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("INSERT INTO skill (id, kind) VALUES (1, 'armor')");
        }

        initializer.initialize();

        try (Connection connection = provider.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM skill")) {
            result.next();
            assertEquals(1, result.getInt(1));
        }
    }

    @Test
    @DisplayName("una relación con ids inexistentes viola la foreign key")
    void invalidForeignKeyIsRejected() throws SQLException {
        DatabaseConnectionProvider provider = provider("constraints.sqlite");
        new DatabaseInitializer(provider).initialize();

        try (Connection connection = provider.getConnection();
             Statement statement = connection.createStatement()) {
            assertThrows(SQLException.class, () -> statement.executeUpdate(
                    "INSERT INTO armor_piece_skill (armor_piece_id, skill_rank_id) VALUES (99, 99)"));
        }
    }

    private DatabaseConnectionProvider provider(String fileName) {
        return new DatabaseConnectionProvider(tempDir.resolve(fileName));
    }
}
