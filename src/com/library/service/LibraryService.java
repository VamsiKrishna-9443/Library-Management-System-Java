package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.BookDAOImpl;
import com.library.dao.IssueDAO;
import com.library.dao.IssueDAOImpl;
import com.library.dao.MemberDAO;
import com.library.dao.MemberDAOImpl;
import com.library.db.DBConnection;
import com.library.exception.BookNotFoundException;
import com.library.exception.InvalidInputException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.Member;
import com.library.util.FineCalculator;
import com.library.util.Validation;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Contains business logic for the Library Management System.
 *
 * Main should call this class instead of directly calling DAO classes.
 */
public class LibraryService {

    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;
    private final IssueDAO issueDAO;

    public LibraryService() {
        this(new BookDAOImpl(), new MemberDAOImpl(), new IssueDAOImpl());
    }

    public LibraryService(BookDAO bookDAO, MemberDAO memberDAO, IssueDAO issueDAO) {
        this.bookDAO = bookDAO;
        this.memberDAO = memberDAO;
        this.issueDAO = issueDAO;
    }

    public boolean addBook(Book book) throws SQLException, InvalidInputException {
        validateBook(book);
        return bookDAO.addBook(book);
    }

    public boolean updateBook(Book book) throws SQLException, InvalidInputException, BookNotFoundException {
        if (book == null) {
            throw new InvalidInputException("Book details cannot be null.");
        }

        validatePositiveId(book.getBookId(), "Book ID");
        validateBook(book);

        boolean updated = bookDAO.updateBook(book);
        if (!updated) {
            throw new BookNotFoundException(book.getBookId());
        }

        return true;
    }

    public boolean deleteBook(int bookId) throws SQLException, InvalidInputException, BookNotFoundException {
        validatePositiveId(bookId, "Book ID");

        boolean deleted = bookDAO.deleteBook(bookId);
        if (!deleted) {
            throw new BookNotFoundException(bookId);
        }

        return true;
    }

    public List<Book> viewBooks() throws SQLException {
        return bookDAO.getAllBooks();
    }

    public Book searchBookById(int bookId) throws SQLException, InvalidInputException, BookNotFoundException {
        validatePositiveId(bookId, "Book ID");

        Book book = bookDAO.searchBook(bookId);
        if (book == null) {
            throw new BookNotFoundException(bookId);
        }

        return book;
    }

    public List<Book> searchBookByTitle(String title) throws SQLException, InvalidInputException {
        if (!Validation.isValidText(title)) {
            throw new InvalidInputException("Book title cannot be empty.");
        }

        return bookDAO.searchBook(Validation.normalizeText(title));
    }

    public boolean checkBookAvailability(int bookId)
            throws SQLException, InvalidInputException, BookNotFoundException {
        validatePositiveId(bookId, "Book ID");
        return searchBookById(bookId).isAvailable();
    }

    public boolean registerMember(Member member) throws SQLException, InvalidInputException {
        validateMember(member);
        return memberDAO.addMember(member);
    }

    public boolean updateMember(Member member) throws SQLException, InvalidInputException, MemberNotFoundException {
        if (member == null) {
            throw new InvalidInputException("Member details cannot be null.");
        }

        validatePositiveId(member.getMemberId(), "Member ID");
        validateMember(member);

        boolean updated = memberDAO.updateMember(member);
        if (!updated) {
            throw new MemberNotFoundException(member.getMemberId());
        }

        return true;
    }

    public boolean deleteMember(int memberId) throws SQLException, InvalidInputException, MemberNotFoundException {
        validatePositiveId(memberId, "Member ID");

        boolean deleted = memberDAO.deleteMember(memberId);
        if (!deleted) {
            throw new MemberNotFoundException(memberId);
        }

        return true;
    }

    public List<Member> viewMembers() throws SQLException {
        return memberDAO.getAllMembers();
    }

    public Member searchMemberById(int memberId)
            throws SQLException, InvalidInputException, MemberNotFoundException {
        validatePositiveId(memberId, "Member ID");

        Member member = memberDAO.searchMember(memberId);
        if (member == null) {
            throw new MemberNotFoundException(memberId);
        }

        return member;
    }

    public List<Member> searchMemberByName(String name) throws SQLException, InvalidInputException {
        if (!Validation.isValidText(name)) {
            throw new InvalidInputException("Member name cannot be empty.");
        }

        return memberDAO.searchMember(Validation.normalizeText(name));
    }

    public boolean issueBook(int bookId, int memberId)
            throws SQLException, InvalidInputException, BookNotFoundException, MemberNotFoundException {
        validatePositiveId(bookId, "Book ID");
        validatePositiveId(memberId, "Member ID");

        Book book = bookDAO.searchBook(bookId);
        if (book == null) {
            throw new BookNotFoundException(bookId);
        }

        if (!book.isAvailable()) {
            throw new IllegalStateException("Book is not available for issue.");
        }

        if (!memberDAO.memberExists(memberId)) {
            throw new MemberNotFoundException(memberId);
        }

        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = FineCalculator.calculateDueDate(issueDate);
        IssueRecord issueRecord = new IssueRecord(bookId, memberId, issueDate, dueDate);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                boolean issueCreated = issueDAO.issueBook(connection, issueRecord);
                boolean quantityUpdated = bookDAO.decreaseAvailableQuantity(connection, bookId);

                if (issueCreated && quantityUpdated) {
                    connection.commit();
                    return true;
                }

                connection.rollback();
                return false;
            } catch (SQLException exception) {
                rollbackQuietly(connection);
                throw exception;
            }
        }
    }

    public String returnBook(int issueId) throws SQLException, InvalidInputException {
        validatePositiveId(issueId, "Issue ID");

        IssueRecord issueRecord = issueDAO.getIssueById(issueId);
        if (issueRecord == null) {
            throw new InvalidInputException("Issue record not found for ID: " + issueId);
        }

        if (issueRecord.isReturned()) {
            throw new IllegalStateException("This book has already been returned.");
        }

        LocalDate returnDate = LocalDate.now();
        BigDecimal fine = FineCalculator.calculateFine(issueRecord.getIssueDate(), returnDate);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                boolean returnUpdated = issueDAO.returnBook(connection, issueId, returnDate, fine);
                boolean quantityUpdated = bookDAO.increaseAvailableQuantity(connection, issueRecord.getBookId());

                if (returnUpdated && quantityUpdated) {
                    connection.commit();
                    return generateReceipt(issueRecord, returnDate, fine);
                }

                connection.rollback();
                throw new IllegalStateException("Book return failed. No records were updated.");
            } catch (SQLException exception) {
                rollbackQuietly(connection);
                throw exception;
            }
        }
    }

    public IssueRecord getIssueRecord(int issueId) throws SQLException, InvalidInputException {
        validatePositiveId(issueId, "Issue ID");
        return issueDAO.getIssueById(issueId);
    }

    public List<IssueRecord> viewIssueRecords() throws SQLException {
        return issueDAO.getAllIssueRecords();
    }

    private void validateBook(Book book) throws InvalidInputException {
        if (book == null) {
            throw new InvalidInputException("Book details cannot be null.");
        }

        if (!Validation.isValidText(book.getTitle())) {
            throw new InvalidInputException("Book title cannot be empty.");
        }

        if (!Validation.isValidText(book.getAuthor())) {
            throw new InvalidInputException("Book author cannot be empty.");
        }

        if (!Validation.isValidText(book.getCategory())) {
            throw new InvalidInputException("Book category cannot be empty.");
        }

        if (!Validation.isValidIsbn(book.getIsbn())) {
            throw new InvalidInputException("Invalid ISBN. Enter a valid ISBN-10 or ISBN-13.");
        }

        if (!Validation.isValidQuantity(book.getQuantity())) {
            throw new InvalidInputException("Book quantity must be greater than zero.");
        }

        if (!Validation.isValidAvailableQuantity(book.getQuantity(), book.getAvailableQuantity())) {
            throw new InvalidInputException("Available quantity must be between 0 and total quantity.");
        }
    }

    private void validateMember(Member member) throws InvalidInputException {
        if (member == null) {
            throw new InvalidInputException("Member details cannot be null.");
        }

        if (!Validation.isValidName(member.getName())) {
            throw new InvalidInputException("Member name must contain at least two characters.");
        }

        if (!Validation.isValidEmail(member.getEmail())) {
            throw new InvalidInputException("Invalid email address.");
        }

        if (!Validation.isValidPhone(member.getPhone())) {
            throw new InvalidInputException("Invalid phone number. Enter a 10-digit Indian mobile number.");
        }

        if (!Validation.isValidText(member.getAddress())) {
            throw new InvalidInputException("Member address cannot be empty.");
        }
    }

    private void validatePositiveId(int id, String fieldName) throws InvalidInputException {
        if (!Validation.isPositiveNumber(id)) {
            throw new InvalidInputException(fieldName + " must be greater than zero.");
        }
    }

    private String generateReceipt(IssueRecord issueRecord, LocalDate returnDate, BigDecimal fine) {
        long lateDays = FineCalculator.calculateLateDays(issueRecord.getIssueDate(), returnDate);

        return """
                ====================================
                         LIBRARY RETURN RECEIPT
                ====================================
                Issue ID    : %d
                Book ID     : %d
                Member ID   : %d
                Issue Date  : %s
                Due Date    : %s
                Return Date : %s
                Late Days   : %d
                Fine        : Rs. %s
                ====================================
                """.formatted(
                issueRecord.getIssueId(),
                issueRecord.getBookId(),
                issueRecord.getMemberId(),
                issueRecord.getIssueDate(),
                issueRecord.getDueDate(),
                returnDate,
                lateDays,
                fine
        );
    }

    private void rollbackQuietly(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            System.err.println("Rollback failed: " + rollbackException.getMessage());
        }
    }
}
