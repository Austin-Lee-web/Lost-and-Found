package com.sti.lostandfound.model;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Shared validation helpers used by the model setters.
 * Keeping the checks here means every entity reports errors in the same format.
 */
public final class FieldValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private FieldValidator() {
        // Utility class: not meant to be instantiated
    }

    /** Returns the trimmed value, or throws if it is blank or too long. */
    public static String requireText(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " must be " + maxLength + " characters or fewer.");
        }
        return trimmed;
    }

    /** Returns the trimmed value, or null if it is blank. Throws if it is too long. */
    public static String optionalText(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return requireText(value, fieldName, maxLength);
    }

    /** Returns the normalised email address, or throws if the format is invalid. */
    public static String requireEmail(String value) {
        if (value == null || !EMAIL_PATTERN.matcher(value.trim()).matches()) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        return value.trim().toLowerCase();
    }

    /** Throws if the date is missing or lies in the future. */
    public static LocalDate requireNotFutureDate(LocalDate date, String fieldName) {
        if (date == null) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(fieldName + " cannot be in the future.");
        }
        return date;
    }
}
