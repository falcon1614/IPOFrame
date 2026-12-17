package com.ipoframe.ipocore.shared.validation;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FinancialRulesTest {

    @Test
    void shouldPreserveExactDecimalArithmetic() {

        BigDecimal result =
            new BigDecimal("0.1")
                .add(new BigDecimal("0.2"));

        assertEquals(
            new BigDecimal("0.3"),
            result
        );
    }

    @Test
    void shouldNormalizeSupportedScale() {

        BigDecimal result =
            FinancialRules.optionalNonNegative(
                new BigDecimal("250.75"),
                "Price",
                24,
                8
            );

        assertEquals(
            new BigDecimal("250.75000000"),
            result
        );
    }

    @Test
    void shouldRejectNegativeAmounts() {

        assertThrows(
            IllegalArgumentException.class,
            () -> FinancialRules.optionalNonNegative(
                new BigDecimal("-1"),
                "Price",
                24,
                8
            )
        );
    }

    @Test
    void shouldRejectPrecisionOverflow() {

        assertThrows(
            IllegalArgumentException.class,
            () -> FinancialRules.optionalNonNegative(
                new BigDecimal("10000000000000000"),
                "Price",
                24,
                8
            )
        );
    }

    @Test
    void shouldRejectRequiredRounding() {

        assertThrows(
            IllegalArgumentException.class,
            () -> FinancialRules.optionalNonNegative(
                new BigDecimal("0.123456789"),
                "Price",
                24,
                8
            )
        );
    }

    @Test
    void shouldPreserveUnknownAmounts() {

        assertNull(
            FinancialRules.optionalNonNegative(
                null,
                "Price",
                24,
                8
            )
        );
    }

    @Test
    void shouldRequireCurrencyEvenForZero() {

        assertThrows(
            IllegalArgumentException.class,
            () -> FinancialRules.requireCurrency(
                null,
                BigDecimal.ZERO
            )
        );
    }
}
