package com.ipoframe.ipocore.shared.validation;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class FinancialRules {

    private FinancialRules() {
    }

    public static BigDecimal optionalNonNegative(
        BigDecimal value,
        String field,
        int precision,
        int scale
    ) {

        if (value == null) {
            return null;
        }

        if (value.signum() < 0) {
            throw new IllegalArgumentException(
                field + " cannot be negative"
            );
        }

        BigDecimal normalized;

        try {
            normalized = value.setScale(
                scale,
                RoundingMode.UNNECESSARY
            );
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                field + " exceeds supported decimal scale",
                exception
            );
        }

        if (normalized.precision() > precision) {
            throw new IllegalArgumentException(
                field + " exceeds supported precision"
            );
        }

        return normalized;
    }

    public static void requireCurrency(
        Object currency,
        BigDecimal... amounts
    ) {

        if (currency != null) {
            return;
        }

        for (BigDecimal amount : amounts) {

            if (amount != null) {
                throw new IllegalArgumentException(
                    "Currency is required for monetary values"
                );
            }
        }
    }

    public static String optionalText(
        String value,
        String field,
        int maxLength
    ) {

        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized = value.strip();

        if (normalized.codePointCount(
                0, normalized.length()
            ) > maxLength) {

            throw new IllegalArgumentException(
                field + " exceeds maximum length"
            );
        }

        return normalized;
    }
}
