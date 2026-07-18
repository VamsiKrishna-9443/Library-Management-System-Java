package com.library.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Calculates fine for late book returns.
 *
 * Fine rule:
 * First 7 days from issue date are free.
 * After 7 days, Rs. 5 is charged per extra day.
 */
public final class FineCalculator {

    public static final int FREE_DAYS = 7;
    public static final BigDecimal DEFAULT_FINE_PER_DAY = BigDecimal.valueOf(5);

    private FineCalculator() {
        // Utility class: object creation is not required.
    }

    public static LocalDate calculateDueDate(LocalDate issueDate) {
        return issueDate.plusDays(FREE_DAYS);
    }

    public static BigDecimal calculateFine(LocalDate issueDate, LocalDate returnDate) {
        return calculateFine(issueDate, returnDate, DEFAULT_FINE_PER_DAY);
    }

    public static BigDecimal calculateFine(LocalDate issueDate, LocalDate returnDate, BigDecimal finePerDay) {
        if (issueDate == null || returnDate == null || finePerDay == null) {
            return BigDecimal.ZERO;
        }

        LocalDate dueDate = calculateDueDate(issueDate);

        if (!returnDate.isAfter(dueDate)) {
            return BigDecimal.ZERO;
        }

        long lateDays = ChronoUnit.DAYS.between(dueDate, returnDate);

        return finePerDay.multiply(BigDecimal.valueOf(lateDays));
    }

    public static long calculateLateDays(LocalDate issueDate, LocalDate returnDate) {
        if (issueDate == null || returnDate == null) {
            return 0;
        }

        LocalDate dueDate = calculateDueDate(issueDate);

        if (!returnDate.isAfter(dueDate)) {
            return 0;
        }

        return ChronoUnit.DAYS.between(dueDate, returnDate);
    }
}
