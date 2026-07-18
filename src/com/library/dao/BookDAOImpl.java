package com.library.dao;

import com.library.db.DBConnection;
import com.library.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of BookDAO.
 *
 * This class contains all SQL operations related to the books table.
 */
public class BookDAOImpl implements BookDAO {

    private static final String INSERT_BOOK = """
            INSERT INTO books (title, author, category, isbn, quantity, available_quantity)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_BOOK = """
            UPDATE books
            SET title = ?, author = ?, category = ?, isbn = ?, quantity = ?, available_quantity = ?
            WHERE book_id = ?
            """;

    private static final String DELETE_BOOK = "DELETE FROM books WHERE book_id = ?";

    private static final String SELECT_BOOK_BY_ID = """
            SELECT book_id, title, author, category, isbn, quantity, available_quantity
            FROM books
            WHERE book_id = ?
            """;

    private static final String SELECT_BOOKS_BY_TITLE = """
            SELECT book_id, title, author, category, isbn, quantity, available_quantity
            FROM books
            WHERE title LIKE ?
            ORDER BY title
            """;

    private static final String SELECT_ALL_BOOKS = """
            SELECT book_id, title, author, category, isbn, quantity, available_quantity
            FROM books
            ORDER BY book_id
            """;

    private static final String CHECK_BOOK_AVAILABLE = """
            SELECT available_quantity
            FROM books
            WHERE book_id = ?
            """;

    private static final String DECREASE_AVAILABLE_QUANTITY = """
            UPDATE books
            SET available_quantity = available_quantity - 1
            WHERE book_id = ? AND available_quantity > 0
            """;

    private static final String INCREASE_AVAILABLE_QUANTITY = """
            UPDATE books
            SET available_quantity = available_quantity + 1
            WHERE book_id = ? AND available_quantity < quantity
            """;

    @Override
    public boolean addBook(Book book) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(INSERT_BOOK)) {

            preparedStatement.setString(1, book.getTitle());
            preparedStatement.setString(2, book.getAuthor());
            preparedStatement.setString(3, book.getCategory());
            preparedStatement.setString(4, book.getIsbn());
            preparedStatement.setInt(5, book.getQuantity());
            preparedStatement.setInt(6, book.getAvailableQuantity());

            return preparedStatement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateBook(Book book) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(UPDATE_BOOK)) {

            preparedStatement.setString(1, book.getTitle());
            preparedStatement.setString(2, book.getAuthor());
            preparedStatement.setString(3, book.getCategory());
            preparedStatement.setString(4, book.getIsbn());
            preparedStatement.setInt(5, book.getQuantity());
            preparedStatement.setInt(6, book.getAvailableQuantity());
            preparedStatement.setInt(7, book.getBookId());

            return preparedStatement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteBook(int bookId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(DELETE_BOOK)) {

            preparedStatement.setInt(1, bookId);

            return preparedStatement.executeUpdate() > 0;
        }
    }

    @Override
    public Book searchBook(int bookId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_BOOK_BY_ID)) {

            preparedStatement.setInt(1, bookId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapBook(resultSet);
                }
            }
        }

        return null;
    }

    @Override
    public List<Book> searchBook(String title) throws SQLException {
        List<Book> books = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_BOOKS_BY_TITLE)) {

            preparedStatement.setString(1, "%" + title + "%");

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    books.add(mapBook(resultSet));
                }
            }
        }

        return books;
    }

    @Override
    public List<Book> getAllBooks() throws SQLException {
        List<Book> books = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_ALL_BOOKS);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                books.add(mapBook(resultSet));
            }
        }

        return books;
    }

    @Override
    public boolean isBookAvailable(int bookId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(CHECK_BOOK_AVAILABLE)) {

            preparedStatement.setInt(1, bookId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next() && resultSet.getInt("available_quantity") > 0;
            }
        }
    }

    @Override
    public boolean decreaseAvailableQuantity(Connection connection, int bookId) throws SQLException {
        // Do not close the connection here because the service layer controls the transaction.
        try (PreparedStatement preparedStatement = connection.prepareStatement(DECREASE_AVAILABLE_QUANTITY)) {
            preparedStatement.setInt(1, bookId);
            return preparedStatement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean increaseAvailableQuantity(Connection connection, int bookId) throws SQLException {
        // Do not close the connection here because the service layer controls the transaction.
        try (PreparedStatement preparedStatement = connection.prepareStatement(INCREASE_AVAILABLE_QUANTITY)) {
            preparedStatement.setInt(1, bookId);
            return preparedStatement.executeUpdate() > 0;
        }
    }

    private Book mapBook(ResultSet resultSet) throws SQLException {
        return new Book(
                resultSet.getInt("book_id"),
                resultSet.getString("title"),
                resultSet.getString("author"),
                resultSet.getString("category"),
                resultSet.getString("isbn"),
                resultSet.getInt("quantity"),
                resultSet.getInt("available_quantity")
        );
    }
}
