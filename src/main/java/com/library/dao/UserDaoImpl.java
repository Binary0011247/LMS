package com.library.dao;

import com.library.model.Admin;
import com.library.model.Role;
import com.library.model.Student;
import com.library.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Optional;

public final class UserDaoImpl implements UserDao {
    @Override
    public long insert(Connection connection, String username, String passwordHash, Role role, Long memberId)
            throws SQLException {
        String sql = "INSERT INTO users(username, password_hash, role, member_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.setString(3, role.name());
            if (memberId == null) {
                statement.setNull(4, Types.INTEGER);
            } else {
                statement.setLong(4, memberId);
            }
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
    public Optional<User> findByUsername(Connection connection, String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, role, member_id FROM users WHERE username = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(result));
            }
        }
    }

    private User map(ResultSet result) throws SQLException {
        long id = result.getLong("id");
        String username = result.getString("username");
        String passwordHash = result.getString("password_hash");
        Role role = Role.valueOf(result.getString("role"));
        if (role == Role.ADMIN) {
            return new Admin(id, username, passwordHash);
        }
        return new Student(id, username, passwordHash, result.getLong("member_id"));
    }
}
