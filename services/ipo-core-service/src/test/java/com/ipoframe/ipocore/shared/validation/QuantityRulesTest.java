package com.ipoframe.ipocore.shared.validation;

import org.junit.jupiter.api.Test;
import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

class QuantityRulesTest {

    @Test
    void shouldPreserveUnknownQuantity() {
        assertNull(
            QuantityRules.optionalQuantity(null, "Quantity")
        );
    }

    @Test
    void shouldAcceptZeroQuantity() {
        assertEquals(
            BigInteger.ZERO,
            QuantityRules.optionalQuantity(
                BigInteger.ZERO, "Quantity"
            )
        );
    }

    @Test
    void shouldAcceptMaximumQuantity() {

        BigInteger max =
            new BigInteger("999999999999999999999999");

        assertEquals(
            max,
            QuantityRules.optionalQuantity(max, "Quantity")
        );
    }

    @Test
    void shouldRejectQuantityOverflow() {

        assertThrows(
            IllegalArgumentException.class,
            () -> QuantityRules.optionalQuantity(
                BigInteger.TEN.pow(24),
                "Quantity"
            )
        );
    }

    @Test
    void shouldRejectNegativeQuantity() {

        assertThrows(
            IllegalArgumentException.class,
            () -> QuantityRules.optionalQuantity(
                BigInteger.valueOf(-1),
                "Quantity"
            )
        );
    }

    @Test
    void shouldAcceptPositiveLotSize() {
        assertEquals(60L, QuantityRules.optionalLotSize(60L));
    }

    @Test
    void shouldRejectZeroLotSize() {

        assertThrows(
            IllegalArgumentException.class,
            () -> QuantityRules.optionalLotSize(0L)
        );
    }

    @Test
    void shouldPreserveUnknownLotSize() {
        assertNull(QuantityRules.optionalLotSize(null));
    }
}
