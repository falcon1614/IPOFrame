package com.ipoframe.ipocore.shared.validation;

import java.math.BigInteger;

public final class QuantityRules {

    private static final BigInteger MAX_QUANTITY =
        BigInteger.TEN.pow(24).subtract(BigInteger.ONE);

    private QuantityRules() {
    }

    public static BigInteger optionalQuantity(
        BigInteger value,
        String field
    ) {

        if (value == null) {
            return null;
        }

        if (value.signum() < 0) {
            throw new IllegalArgumentException(
                field + " cannot be negative"
            );
        }

        if (value.compareTo(MAX_QUANTITY) > 0) {
            throw new IllegalArgumentException(
                field + " exceeds supported precision"
            );
        }

        return value;
    }

    public static Long optionalLotSize(Long value) {

        if (value != null && value <= 0) {
            throw new IllegalArgumentException(
                "Lot size must be positive"
            );
        }

        return value;
    }
}
