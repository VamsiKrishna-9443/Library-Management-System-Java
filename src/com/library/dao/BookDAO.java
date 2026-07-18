package com.library.dao;

import com.library.model.Book;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Defines database operations related to books.
 *
 * This is an interface, so it only declares what operations are required.
 * The actual JDBC code will be written in the implementation class.
 */
public interface BookDAO {

    boolean addBook(Book book) throws SQLException;

    boolean updateBook(Book book) throws SQLException;

    boolean deleteBook(int bookId) throws SQLException;

    Book searchBook(int bookId) throws SQLException;

    List<Book> searchBook(String title) throws SQLException;

    List<Book> getAllBooks() throws SQLException;

    boolean isBookAvailable(int bookId) throws SQLException;

    boolean decreaseAvailableQuantity(Connection connection, int bookId) throws SQLException;

    boolean increaseAvailableQuantity(Connection connection, int bookId) throws SQLException;
}

