package com.library.util;

/**
 * Contains reusable validation methods for user input and model data.
 *
 * The methods return boolean values so Main or Service classes can decide
 * what message to show to the user.
 */
public final class Validation {

    private static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String PHONE_PATTERN = "^[6-9][0-9]{9}$";

    private Validation() {
        // Utility class: object creation is not required.
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidText(String value) {
        return !isBlank(value);
    }

    public static boolean isValidName(String name) {
        return !isBlank(name) && name.trim().length() >= 2;
    }

    public static boolean isValidEmail(String email) {
        return !isBlank(email) && email.trim().matches(EMAIL_PATTERN);
    }

    public static boolean isValidPhone(String phone) {
        return !isBlank(phone) && phone.trim().matches(PHONE_PATTERN);
    }

    public static boolean isPositiveNumber(int number) {
        return number > 0;
    }

    public static boolean isNonNegativeNumber(int number) {
        return number >= 0;
    }

    public static boolean isValidQuantity(int quantity) {
        return quantity > 0;
    }

    public static boolean isValidAvailableQuantity(int quantity, int availableQuantity) {
        return quantity >= 0 && availableQuantity >= 0 && availableQuantity <= quantity;
    }

    public static boolean isValidIsbn(String isbn) {
        if (isBlank(isbn)) {
            return false;
        }

        String cleanedIsbn = isbn.replace("-", "").replace(" ", "").trim();

        return cleanedIsbn.matches("[0-9]{13}")
                || cleanedIsbn.matches("[0-9]{9}[0-9Xx]");
    }

    public static String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }
}
