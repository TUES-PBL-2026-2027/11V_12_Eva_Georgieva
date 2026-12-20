package com.phagematch.domain.common;

import java.util.UUID;
import java.util.regex.Pattern;

public final class Guard {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private Guard() {
    }

    public static UUID requireNonNullUuid(UUID value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null.");
        }
        return value;
    }

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    public static String requireValidEmail(String email, String fieldName) {
        String trimmed = requireNonBlank(email, fieldName);
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("'" + email + "' is not a valid email address.");
        }
        return trimmed;
    }
}
