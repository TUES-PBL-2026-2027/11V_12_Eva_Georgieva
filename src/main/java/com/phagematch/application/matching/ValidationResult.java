package com.phagematch.application.matching;

public record ValidationResult(boolean isValid, String reason) {

    public static ValidationResult valid() {
        return new ValidationResult(true, "");
    }

    public static ValidationResult invalid(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Rejection reason must not be blank.");
        }
        return new ValidationResult(false, reason);
    }
}
