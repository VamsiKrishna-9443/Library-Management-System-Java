package com.library.dao;

import com.library.model.IssueRecord;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Defines database operations related to issuing and returning books.
 */
public interface IssueDAO {

    boolean issueBook(Connection connection, IssueRecord issueRecord) throws SQLException;

    boolean returnBook(Connection connection, int issueId, LocalDate returnDate, BigDecimal fine) throws SQLException;

    IssueRecord getIssueById(int issueId) throws SQLException;

    IssueRecord getActiveIssue(int bookId, int memberId) throws SQLException;

    List<IssueRecord> getAllIssueRecords() throws SQLException;
}
