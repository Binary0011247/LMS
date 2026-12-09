package com.library.dao;

import com.library.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class BookDaoImpl implements BookDao {
    private static final String SELECT = """
            SELECT id, title, author, isbn, category, quantity, available
            FROM books
            """;

    @Override
    public long insert(Connection connection, Book book) throws SQLException {
        String sql = """
                INSERT INTO books(title, author, isbn, category, quantity, available)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, book.getTitle());
            statement.setString(2, book.getAuthor());
            statement.setString(3, book.getIsbn());
            statement.setString(4, book.getCategory());
            statement.setInt(5, book.getQuantity());
            statement.setInt(6, book.getAvailable());
            statement.executeUpdate();
            return generatedId(statement);
        }
    }

    @Override
    public void update(Connection connection, Book book) throws SQLException {
        String sql = """
                UPDATE books
                SET title = ?, author = ?, isbn = ?, category = ?, quantity = ?, available = ?
                WHERE id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, book.getTitle());
            statement.setString(2, book.getAuthor());
            statement.setString(3, book.getIsbn());
            statement.setString(4, book.getCategory());
            statement.setInt(5, book.getQuantity());
            statement.setInt(6, book.getAvailable());
            statement.setLong(7, book.getId());
            statement.executeUpdate();
        }
    }

    @Override
    public boolean deleteById(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM books WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public Optional<Book> findById(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(map(result));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public Optional<Book> findByIsbn(Connection connection, String isbn) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE isbn = ?")) {
            statement.setString(1, isbn);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(map(result));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Book> findAll(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY title")) {
            return collect(statement);
        }
    }

    @Override
    public List<Book> search(Connection connection, String query) throws SQLException {
        String sql = SELECT + """
                 WHERE lower(title) LIKE ? ESCAPE '\\'
                    OR lower(author) LIKE ? ESCAPE '\\'
                    OR lower(isbn) LIKE ? ESCAPE '\\'
                    OR lower(category) LIKE ? ESCAPE '\\'
                 ORDER BY title
                """;
        String like = likePattern(query);
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, like);
            statement.setString(2, like);
            statement.setString(3, like);
            statement.setString(4, like);
            return collect(statement);
        }
    }

    @Override
    public boolean decrementAvailable(Connection connection, long id) throws SQLException {
        String sql = "UPDATE books SET available = available - 1 WHERE id = ? AND available > 0";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean incrementAvailable(Connection connection, long id) throws SQLException {
        String sql = "UPDATE books SET available = available + 1 WHERE id = ? AND available < quantity";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private List<Book> collect(PreparedStatement statement) throws SQLException {
        List<Book> books = new ArrayList<>();
        try (ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                books.add(map(result));
            }
        }
        return books;
    }

    private Book map(ResultSet result) throws SQLException {
        return new Book(
                result.getLong("id"),
                result.getString("title"),
                result.getString("author"),
                result.getString("isbn"),
                result.getString("category"),
                result.getInt("quantity"),
                result.getInt("available"));
    }

    private long generatedId(PreparedStatement statement) throws SQLException {
        try (ResultSet keys = statement.getGeneratedKeys()) {
            if (!keys.next()) {
                throw new SQLException("Insert succeeded but no generated id was returned.");
            }
            return keys.getLong(1);
        }
    }

    private String likePattern(String query) {
        String escaped = query.toLowerCase()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
