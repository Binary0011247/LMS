package com.library.dao;

import com.library.model.IssueRecord;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IssueDao {
    long insert(Connection connection, long bookId, long memberId, LocalDate issueDate, LocalDate dueDate)
            throws SQLException;

    void markReturned(Connection connection, long id, LocalDate returnDate, double lateFee) throws SQLException;

    Optional<IssueRecord> findById(Connection connection, long id) throws SQLException;

    boolean hasOpenIssue(Connection connection, long memberId, long bookId) throws SQLException;

    int countOpenByBook(Connection connection, long bookId) throws SQLException;

    int countByBook(Connection connection, long bookId) throws SQLException;

    List<IssueRecord> findOpen(Connection connection) throws SQLException;

    List<IssueRecord> findOverdue(Connection connection, LocalDate today) throws SQLException;

    List<IssueRecord> findByMember(Connection connection, long memberId) throws SQLException;

    List<IssueRecord> findOpenByMember(Connection connection, long memberId) throws SQLException;
}
