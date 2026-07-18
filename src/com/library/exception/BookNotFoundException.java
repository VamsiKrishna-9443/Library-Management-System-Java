package com.library.exception;

/**
 * Thrown when a requested book record does not exist in the database.
 */
public class BookNotFoundException extends Exception {

    public BookNotFoundException(String message) {
        super(message);
    }

    public BookNotFoundException(int bookId) {
        super("Book not found for ID: " + bookId);
    }
}
