package com.library.dao;

import com.library.model.Member;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface MemberDao {
    long insert(Connection connection, String name, String email, String phone) throws SQLException;

    void update(Connection connection, long id, String name, String email, String phone) throws SQLException;

    void updateActive(Connection connection, long id, boolean active) throws SQLException;

    Optional<Member> findById(Connection connection, long id) throws SQLException;

    Optional<Member> findByEmail(Connection connection, String email) throws SQLException;

    List<Member> findAll(Connection connection) throws SQLException;
}
