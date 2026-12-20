package com.phagematch.domain.valueobjects;

import java.util.Objects;

public final class FastaSequence {

    private final String rawValue;
    private final String value;

    public FastaSequence(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new IllegalArgumentException("FASTA sequence cannot be empty.");
        }

        this.rawValue = rawValue;
        this.value = parseAndValidate(rawValue);
    }

    public String getRawValue() {
        return rawValue;
    }

    public String getValue() {
        return value;
    }

    public int getLength() {
        return value.length();
    }

    private static String parseAndValidate(String raw) {
        StringBuilder builder = new StringBuilder();
        String[] lines = raw.split("\\R");

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith(">")) {
                continue;
            }

            for (int i = 0; i < trimmed.length(); i++) {
                char ch = trimmed.charAt(i);
                char upper = Character.toUpperCase(ch);
                if (upper != 'A' && upper != 'T' && upper != 'C' && upper != 'G' && upper != 'N') {
                    throw new IllegalArgumentException(
                        "Invalid nucleotide '" + ch + "' in FASTA sequence. Only A, T, C, G, and N are allowed."
                    );
                }
                builder.append(upper);
            }
        }

        if (builder.isEmpty()) {
            throw new IllegalArgumentException("FASTA sequence must contain at least one nucleotide.");
        }

        return builder.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof FastaSequence other)) {
            return false;
        }
        return Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
