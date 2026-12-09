package com.library.dao;

import com.library.model.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class MemberDaoImpl implements MemberDao {
    private static final String SELECT = """
            SELECT m.id, m.name, m.email, m.phone, m.active, u.username
            FROM members m
            LEFT JOIN users u ON u.member_id = m.id
            """;

    @Override
    public long insert(Connection connection, String name, String email, String phone) throws SQLException {
        String sql = "INSERT INTO members(name, email, phone, active) VALUES (?, ?, ?, 1)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, phone);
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
    public void update(Connection connection, long id, String name, String email, String phone) throws SQLException {
        String sql = "UPDATE members SET name = ?, email = ?, phone = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, phone);
            statement.setLong(4, id);
            statement.executeUpdate();
        }
    }

    @Override
    public void updateActive(Connection connection, long id, boolean active) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE members SET active = ? WHERE id = ?")) {
            statement.setInt(1, active ? 1 : 0);
            statement.setLong(2, id);
            statement.executeUpdate();
        }
    }

    @Override
    public Optional<Member> findById(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE m.id = ?")) {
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
    public Optional<Member> findByEmail(Connection connection, String email) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE m.email = ?")) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(map(result));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Member> findAll(Connection connection) throws SQLException {
        List<Member> members = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY m.name")) {
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    members.add(map(result));
                }
            }
        }
        return members;
    }

    private Member map(ResultSet result) throws SQLException {
        return new Member(
                result.getLong("id"),
                result.getString("name"),
                result.getString("email"),
                result.getString("phone"),
                result.getInt("active") == 1,
                result.getString("username"));
    }
}
