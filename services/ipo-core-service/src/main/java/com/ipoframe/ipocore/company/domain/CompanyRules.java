package com.ipoframe.ipocore.company.domain;

public final class CompanyRules {

    private CompanyRules() {
    }

    public static String requiredText(
        String value,
        String field,
        int maxLength
    ) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                field + " must not be blank"
            );
        }

        String normalized = value.strip();

        if (normalized.codePointCount(
                0, normalized.length()
            ) > maxLength) {

            throw new IllegalArgumentException(
                field + " exceeds maximum length "
                    + maxLength
            );
        }

        return normalized;
    }

    public static String optionalText(
        String value,
        String field,
        int maxLength
    ) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return requiredText(value, field, maxLength);
    }
}
