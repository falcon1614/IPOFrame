package com.ipoframe.ipocore.listing.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

class ListingCalculationsTest {

    @Test
    void shouldCalculatePositiveListingReturn() {

        BigDecimal result =
            ListingCalculations.listingReturnPercent(
                new BigDecimal("250"), "INR",
                new BigDecimal("300"), "INR"
            ).orElseThrow();

        assertEquals(new BigDecimal("20.00000000"), result);
    }

    @Test
    void shouldCalculateNegativeListingReturn() {

        BigDecimal result =
            ListingCalculations.listingReturnPercent(
                new BigDecimal("250"), "INR",
                new BigDecimal("200"), "INR"
            ).orElseThrow();

        assertEquals(new BigDecimal("-20.00000000"), result);
    }

    @Test
    void shouldCalculateZeroReturn() {

        BigDecimal result =
            ListingCalculations.listingReturnPercent(
                new BigDecimal("250"), "INR",
                new BigDecimal("250"), "INR"
            ).orElseThrow();

        assertEquals(0, result.signum());
    }

    @Test
    void shouldRejectZeroOfferPrice() {

        assertTrue(
            ListingCalculations.listingReturnPercent(
                BigDecimal.ZERO, "INR",
                new BigDecimal("300"), "INR"
            ).isEmpty()
        );
    }

    @Test
    void shouldRejectCrossCurrencyComparison() {

        assertTrue(
            ListingCalculations.listingReturnPercent(
                new BigDecimal("250"), "INR",
                new BigDecimal("300"), "USD"
            ).isEmpty()
        );
    }

    @Test
    void shouldPreserveUnknownListingReturn() {

        assertTrue(
            ListingCalculations.listingReturnPercent(
                new BigDecimal("250"), "INR",
                null, "INR"
            ).isEmpty()
        );
    }

    @Test
    void shouldCalculateApplicationAmount() {

        BigDecimal result =
            ListingCalculations.applicationAmount(
                new BigDecimal("250.75"), 60L
            ).orElseThrow();

        assertEquals(new BigDecimal("15045.00"), result);
    }

    @Test
    void shouldCalculateGrossOfferingValue() {

        BigDecimal result =
            ListingCalculations.grossOfferingValue(
                new BigDecimal("250"),
                new BigInteger("10000000"),
                new BigInteger("5000000")
            ).orElseThrow();

        assertEquals(new BigDecimal("3750000000"), result);
    }

    @Test
    void shouldNotTreatUnknownQuantityAsZero() {

        assertTrue(
            ListingCalculations.grossOfferingValue(
                new BigDecimal("250"),
                new BigInteger("10000000"),
                null
            ).isEmpty()
        );
    }

    @Test
    void shouldRoundRecurringPercentage() {

        BigDecimal result =
            ListingCalculations.listingReturnPercent(
                new BigDecimal("3"), "USD",
                new BigDecimal("4"), "USD"
            ).orElseThrow();

        assertEquals(new BigDecimal("33.33333333"), result);
    }
}
