package com.library.exception;

/**
 * Thrown when a requested member record does not exist in the database.
 */
public class MemberNotFoundException extends Exception {

    public MemberNotFoundException(String message) {
        super(message);
    }

    public MemberNotFoundException(int memberId) {
        super("Member not found for ID: " + memberId);
    }
}
