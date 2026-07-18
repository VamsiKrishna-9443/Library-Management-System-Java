package com.library.dao;

import com.library.db.DBConnection;
import com.library.model.IssueRecord;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of IssueDAO.
 *
 * This class contains all SQL operations related to the issued_books table.
 */
public class IssueDAOImpl implements IssueDAO {

    private static final String INSERT_ISSUE_RECORD = """
            INSERT INTO issued_books (book_id, member_id, issue_date, due_date, fine)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_RETURN_RECORD = """
            UPDATE issued_books
            SET return_date = ?, fine = ?
            WHERE issue_id = ? AND return_date IS NULL
            """;

    private static final String SELECT_ISSUE_BY_ID = """
            SELECT issue_id, book_id, member_id, issue_date, due_date, return_date, fine
            FROM issued_books
            WHERE issue_id = ?
            """;

    private static final String SELECT_ACTIVE_ISSUE = """
            SELECT issue_id, book_id, member_id, issue_date, due_date, return_date, fine
            FROM issued_books
            WHERE book_id = ? AND member_id = ? AND return_date IS NULL
            ORDER BY issue_date DESC
            LIMIT 1
            """;

    private static final String SELECT_ALL_ISSUE_RECORDS = """
            SELECT issue_id, book_id, member_id, issue_date, due_date, return_date, fine
            FROM issued_books
            ORDER BY issue_id
            """;

    @Override
    public boolean issueBook(Connection connection, IssueRecord issueRecord) throws SQLException {
        // Do not close the connection here because the service layer controls the transaction.
        try (PreparedStatement preparedStatement = connection.prepareStatement(INSERT_ISSUE_RECORD)) {
            preparedStatement.setInt(1, issueRecord.getBookId());
            preparedStatement.setInt(2, issueRecord.getMemberId());
            preparedStatement.setDate(3, Date.valueOf(issueRecord.getIssueDate()));
            preparedStatement.setDate(4, Date.valueOf(issueRecord.getDueDate()));
            preparedStatement.setBigDecimal(5, issueRecord.getFine());

            return preparedStatement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean returnBook(Connection connection, int issueId, LocalDate returnDate, BigDecimal fine)
            throws SQLException {
        // Do not close the connection here because the service layer controls the transaction.
        try (PreparedStatement preparedStatement = connection.prepareStatement(UPDATE_RETURN_RECORD)) {
            preparedStatement.setDate(1, Date.valueOf(returnDate));
            preparedStatement.setBigDecimal(2, fine);
            preparedStatement.setInt(3, issueId);

            return preparedStatement.executeUpdate() > 0;
        }
    }

    @Override
    public IssueRecord getIssueById(int issueId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_ISSUE_BY_ID)) {

            preparedStatement.setInt(1, issueId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapIssueRecord(resultSet);
                }
            }
        }

        return null;
    }

    @Override
    public IssueRecord getActiveIssue(int bookId, int memberId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_ACTIVE_ISSUE)) {

            preparedStatement.setInt(1, bookId);
            preparedStatement.setInt(2, memberId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapIssueRecord(resultSet);
                }
            }
        }

        return null;
    }

    @Override
    public List<IssueRecord> getAllIssueRecords() throws SQLException {
        List<IssueRecord> issueRecords = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_ALL_ISSUE_RECORDS);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                issueRecords.add(mapIssueRecord(resultSet));
            }
        }

        return issueRecords;
    }

    private IssueRecord mapIssueRecord(ResultSet resultSet) throws SQLException {
        Date returnSqlDate = resultSet.getDate("return_date");

        return new IssueRecord(
                resultSet.getInt("issue_id"),
                resultSet.getInt("book_id"),
                resultSet.getInt("member_id"),
                resultSet.getDate("issue_date").toLocalDate(),
                resultSet.getDate("due_date").toLocalDate(),
                returnSqlDate == null ? null : returnSqlDate.toLocalDate(),
                resultSet.getBigDecimal("fine")
        );
    }
}
