package com.library.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents one book issue or return record.
 *
 * This class maps to the issued_books table in the database.
 */
public class IssueRecord {

    private int issueId;
    private int bookId;
    private int memberId;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private BigDecimal fine = BigDecimal.ZERO;

    public IssueRecord() {
        // Default constructor is useful when values are set later using setters.
    }

    public IssueRecord(int bookId, int memberId, LocalDate issueDate, LocalDate dueDate) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.fine = BigDecimal.ZERO;
    }

    public IssueRecord(int issueId, int bookId, int memberId, LocalDate issueDate,
                       LocalDate dueDate, LocalDate returnDate, BigDecimal fine) {
        this.issueId = issueId;
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fine = fine;
    }

    public int getIssueId() {
        return issueId;
    }

    public void setIssueId(int issueId) {
        this.issueId = issueId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public BigDecimal getFine() {
        return fine;
    }

    public void setFine(BigDecimal fine) {
        this.fine = fine == null ? BigDecimal.ZERO : fine;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    @Override
    public String toString() {
        return "Issue ID: " + issueId
                + ", Book ID: " + bookId
                + ", Member ID: " + memberId
                + ", Issue Date: " + issueDate
                + ", Due Date: " + dueDate
                + ", Return Date: " + (returnDate == null ? "Not returned" : returnDate)
                + ", Fine: Rs. " + fine;
    }
}
