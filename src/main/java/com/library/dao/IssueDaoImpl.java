package com.library.dao;

import com.library.model.IssueRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class IssueDaoImpl implements IssueDao {
    private static final String SELECT = """
            SELECT i.id, i.book_id, i.member_id, b.title AS book_title, m.name AS member_name,
                   i.issue_date, i.due_date, i.return_date, i.late_fee
            FROM issues i
            JOIN books b ON b.id = i.book_id
            JOIN members m ON m.id = i.member_id
            """;

    @Override
    public long insert(Connection connection, long bookId, long memberId, LocalDate issueDate, LocalDate dueDate)
            throws SQLException {
        String sql = """
                INSERT INTO issues(book_id, member_id, issue_date, due_date, return_date, late_fee)
                VALUES (?, ?, ?, ?, NULL, 0)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, bookId);
            statement.setLong(2, memberId);
            statement.setString(3, issueDate.toString());
            statement.setString(4, dueDate.toString());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Insert succeeded but no generated id was returned.");
                }
                return keys.getLong(1);
            }
        }
    }

    @Override
    public void markReturned(Connection connection, long id, LocalDate returnDate, double lateFee) throws SQLException {
        String sql = """
                UPDATE issues
                SET return_date = ?, late_fee = ?
                WHERE id = ? AND return_date IS NULL
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, returnDate.toString());
            statement.setDouble(2, lateFee);
            statement.setLong(3, id);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Issue " + id + " is not an open loan.");
            }
        }
    }

    @Override
    public Optional<IssueRecord> findById(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE i.id = ?")) {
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
    public boolean hasOpenIssue(Connection connection, long memberId, long bookId) throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM issues
                WHERE member_id = ? AND book_id = ? AND return_date IS NULL
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, memberId);
            statement.setLong(2, bookId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getInt(1) > 0;
            }
        }
    }

    @Override
    public int countOpenByBook(Connection connection, long bookId) throws SQLException {
        return count(connection, "SELECT COUNT(*) FROM issues WHERE book_id = ? AND return_date IS NULL", bookId);
    }

    @Override
    public int countByBook(Connection connection, long bookId) throws SQLException {
        return count(connection, "SELECT COUNT(*) FROM issues WHERE book_id = ?", bookId);
    }

    private int count(Connection connection, String sql, long bookId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, bookId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    @Override
    public List<IssueRecord> findOpen(Connection connection) throws SQLException {
        return list(connection, SELECT + " WHERE i.return_date IS NULL ORDER BY i.due_date", null);
    }

    @Override
    public List<IssueRecord> findOverdue(Connection connection, LocalDate today) throws SQLException {
        String sql = SELECT + " WHERE i.return_date IS NULL AND i.due_date < ? ORDER BY i.due_date";
        return list(connection, sql, today);
    }

    @Override
    public List<IssueRecord> findByMember(Connection connection, long memberId) throws SQLException {
        String sql = SELECT + " WHERE i.member_id = ? ORDER BY i.issue_date DESC, i.id DESC";
        List<IssueRecord> records = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, memberId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    records.add(map(result));
                }
            }
        }
        return records;
    }

    @Override
    public List<IssueRecord> findOpenByMember(Connection connection, long memberId) throws SQLException {
        String sql = SELECT + " WHERE i.member_id = ? AND i.return_date IS NULL ORDER BY i.due_date";
        List<IssueRecord> records = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, memberId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    records.add(map(result));
                }
            }
        }
        return records;
    }

    private List<IssueRecord> list(Connection connection, String sql, LocalDate today) throws SQLException {
        List<IssueRecord> records = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            if (today != null) {
                statement.setString(1, today.toString());
            }
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    records.add(map(result));
                }
            }
        }
        return records;
    }

    private IssueRecord map(ResultSet result) throws SQLException {
        String returned = result.getString("return_date");
        return new IssueRecord(
                result.getLong("id"),
                result.getLong("book_id"),
                result.getLong("member_id"),
                result.getString("book_title"),
                result.getString("member_name"),
                LocalDate.parse(result.getString("issue_date")),
                LocalDate.parse(result.getString("due_date")),
                returned == null ? null : LocalDate.parse(returned),
                result.getDouble("late_fee"));
    }
}
