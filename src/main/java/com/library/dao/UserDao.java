package com.library.dao;

import com.library.model.Role;
import com.library.model.User;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public interface UserDao {
    long insert(Connection connection, String username, String passwordHash, Role role, Long memberId)
            throws SQLException;

    Optional<User> findByUsername(Connection connection, String username) throws SQLException;
}
