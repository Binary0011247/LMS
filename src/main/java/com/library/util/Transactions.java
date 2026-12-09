package com.library.util;

import java.sql.Connection;
import java.sql.SQLException;

public final class Transactions {
    private Transactions() {
    }

    @FunctionalInterface
    public interface Work<T> {
        T apply(Connection connection) throws SQLException;
    }

    public static <T> T read(Work<T> work) {
        try (Connection connection = DatabaseManager.getConnection()) {
            return work.apply(connection);
        } catch (SQLException exception) {
            throw DatabaseManager.translate(exception);
        }
    }

    public static <T> T write(Work<T> work) {
        try (Connection connection = DatabaseManager.getConnection()) {
            connection.setAutoCommit(false);
            try {
                T result = work.apply(connection);
                connection.commit();
                return result;
            } catch (SQLException exception) {
                rollbackQuietly(connection);
                throw DatabaseManager.translate(exception);
            } catch (RuntimeException exception) {
                rollbackQuietly(connection);
                throw exception;
            }
        } catch (SQLException exception) {
            throw DatabaseManager.translate(exception);
        }
    }

    private static void rollbackQuietly(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // Keep the original failure. A rollback error is secondary.
        }
    }
}
