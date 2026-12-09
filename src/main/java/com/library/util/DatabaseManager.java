package com.library.util;

import com.library.exception.LibraryException;
import com.library.exception.ValidationException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens the SQLite file, creates tables from schema.sql, and seeds the default admin.
 */
public final class DatabaseManager {
    private static final String DEFAULT_URL = "jdbc:sqlite:library.db";
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private static String jdbcUrl = DEFAULT_URL;

    private DatabaseManager() {
    }

    public static synchronized void initialize() {
        try (Connection connection = getConnection()) {
            createSchema(connection);
            seedAdmin(connection);
        } catch (SQLException | IOException exception) {
            throw new LibraryException("Could not initialize the database.", exception);
        }
    }

    /**
     * Points the app at a throwaway database file and rebuilds the schema. Used by tests.
     */
    public static synchronized void resetForTests(Path databaseFile) {
        jdbcUrl = "jdbc:sqlite:" + databaseFile.toAbsolutePath();
        try (Connection connection = getConnection()) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("DROP TABLE IF EXISTS issues");
                statement.execute("DROP TABLE IF EXISTS users");
                statement.execute("DROP TABLE IF EXISTS books");
                statement.execute("DROP TABLE IF EXISTS members");
            }
            createSchema(connection);
            seedAdmin(connection);
        } catch (SQLException | IOException exception) {
            throw new LibraryException("Could not reset the test database.", exception);
        }
    }

    public static synchronized Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(jdbcUrl);
        try {
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }
            return connection;
        } catch (SQLException exception) {
            connection.close();
            throw exception;
        }
    }

    public static LibraryException translate(SQLException exception) {
        String message = exception.getMessage() == null ? "" : exception.getMessage().toLowerCase();
        if (message.contains("unique")) {
            return new ValidationException("That value must be unique and is already in use.");
        }
        return new LibraryException("Database error: " + exception.getMessage(), exception);
    }

    private static void createSchema(Connection connection) throws SQLException, IOException {
        String sql = loadSchema();
        try (Statement statement = connection.createStatement()) {
            for (String raw : sql.split(";")) {
                String command = raw.trim();
                if (!command.isEmpty()) {
                    statement.execute(command);
                }
            }
        }
    }

    private static String loadSchema() throws IOException {
        try (InputStream input = DatabaseManager.class.getResourceAsStream("/schema.sql")) {
            if (input == null) {
                throw new IOException("schema.sql was not found on the classpath.");
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void seedAdmin(Connection connection) throws SQLException {
        try (PreparedStatement count = connection.prepareStatement(
                "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")) {
            try (ResultSet result = count.executeQuery()) {
                if (result.next() && result.getInt(1) > 0) {
                    return;
                }
            }
        }
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO users(username, password_hash, role, member_id) VALUES (?, ?, 'ADMIN', NULL)")) {
            insert.setString(1, ADMIN_USERNAME);
            insert.setString(2, PasswordUtil.hash(ADMIN_PASSWORD));
            insert.executeUpdate();
        }
    }
}
