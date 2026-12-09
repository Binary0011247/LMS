package com.library.util;

import com.library.exception.ValidationException;

import java.util.regex.Pattern;

public final class Validators {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern USERNAME = Pattern.compile("^[a-z0-9._]{3,20}$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+()\\-\\s]{7,20}$");

    private Validators() {
    }

    public static String requiredText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " is required.");
        }
        return value.trim();
    }

    public static int positive(int value, String field) {
        if (value <= 0) {
            throw new ValidationException(field + " must be greater than 0.");
        }
        return value;
    }

    public static String isbn(String value) {
        String cleaned = requiredText(value, "ISBN").replace("-", "").replace(" ", "").toUpperCase();
        if (!cleaned.matches("\\d{13}|\\d{9}[\\dX]")) {
            throw new ValidationException("ISBN must be 10 or 13 digits. Hyphens are optional.");
        }
        return cleaned;
    }

    public static String email(String value) {
        String cleaned = requiredText(value, "Email").toLowerCase();
        if (!EMAIL.matcher(cleaned).matches()) {
            throw new ValidationException("Enter a valid email address.");
        }
        return cleaned;
    }

    public static String username(String value) {
        String cleaned = requiredText(value, "Username").toLowerCase();
        if (!USERNAME.matcher(cleaned).matches()) {
            throw new ValidationException("Username must be 3-20 characters: letters, digits, dot, or underscore.");
        }
        return cleaned;
    }

    public static String password(String value) {
        String cleaned = value == null ? "" : value.trim();
        if (cleaned.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters.");
        }
        return cleaned;
    }

    public static String phone(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String cleaned = value.trim();
        if (!PHONE.matcher(cleaned).matches()) {
            throw new ValidationException("Phone must be 7-20 characters (digits, spaces, +, -, parentheses).");
        }
        return cleaned;
    }
}
