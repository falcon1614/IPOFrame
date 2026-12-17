package com.ipoframe.ipocore.listing.domain;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Optional;

public final class ListingCalculations {

    private static final BigDecimal HUNDRED =
        new BigDecimal("100");

    private ListingCalculations() {
    }

    public static Optional<BigDecimal> listingReturnPercent(
        BigDecimal offerPrice,
        String offerCurrency,
        BigDecimal listingPrice,
        String listingCurrency
    ) {

        if (offerPrice == null
                || listingPrice == null
                || offerCurrency == null
                || listingCurrency == null
                || offerCurrency.isBlank()
                || listingCurrency.isBlank()) {

            return Optional.empty();
        }

        if (offerPrice.signum() <= 0
                || listingPrice.signum() < 0
                || !offerCurrency.equals(listingCurrency)) {

            return Optional.empty();
        }

        BigDecimal result = listingPrice
            .subtract(offerPrice)
            .multiply(HUNDRED)
            .divide(
                offerPrice,
                8,
                RoundingMode.HALF_EVEN
            );

        return Optional.of(result);
    }

    public static Optional<BigDecimal> applicationAmount(
        BigDecimal price,
        Long lotSize
    ) {

        if (price == null
                || lotSize == null
                || price.signum() < 0
                || lotSize <= 0) {

            return Optional.empty();
        }

        return Optional.of(
            price.multiply(BigDecimal.valueOf(lotSize))
        );
    }

    public static Optional<BigDecimal> grossOfferingValue(
        BigDecimal price,
        BigInteger primaryQuantity,
        BigInteger secondaryQuantity
    ) {

        if (price == null
                || primaryQuantity == null
                || secondaryQuantity == null
                || price.signum() < 0
                || primaryQuantity.signum() < 0
                || secondaryQuantity.signum() < 0) {

            return Optional.empty();
        }

        BigInteger totalQuantity =
            primaryQuantity.add(secondaryQuantity);

        return Optional.of(
            price.multiply(new BigDecimal(totalQuantity))
        );
    }
}
