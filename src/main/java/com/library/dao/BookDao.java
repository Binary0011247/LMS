package com.library.dao;

import com.library.model.Book;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BookDao {
    long insert(Connection connection, Book book) throws SQLException;

    void update(Connection connection, Book book) throws SQLException;

    boolean deleteById(Connection connection, long id) throws SQLException;

    Optional<Book> findById(Connection connection, long id) throws SQLException;

    Optional<Book> findByIsbn(Connection connection, String isbn) throws SQLException;

    List<Book> findAll(Connection connection) throws SQLException;

    List<Book> search(Connection connection, String query) throws SQLException;

    boolean decrementAvailable(Connection connection, long id) throws SQLException;

    boolean incrementAvailable(Connection connection, long id) throws SQLException;
}
