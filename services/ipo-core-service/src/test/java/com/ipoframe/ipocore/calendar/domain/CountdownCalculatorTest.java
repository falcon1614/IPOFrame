package com.ipoframe.ipocore.calendar.domain;

import org.junit.jupiter.api.Test;

import java.time.*;

import static org.junit.jupiter.api.Assertions.*;

class CountdownCalculatorTest {

    private final Clock clock = Clock.fixed(
        Instant.parse("2026-12-17T10:00:00Z"),
        ZoneOffset.UTC
    );

    @Test
    void shouldCalculateFutureCountdown() {

        Duration result = CountdownCalculator.remaining(
            Instant.parse("2026-12-17T12:30:00Z"),
            clock
        ).orElseThrow();

        assertEquals(
            Duration.ofMinutes(150),
            result
        );
    }

    @Test
    void shouldReturnZeroAtTargetTime() {

        assertEquals(
            Duration.ZERO,
            CountdownCalculator.remaining(
                clock.instant(), clock
            ).orElseThrow()
        );
    }

    @Test
    void shouldNotReturnNegativeCountdown() {

        assertEquals(
            Duration.ZERO,
            CountdownCalculator.remaining(
                clock.instant().minusSeconds(60),
                clock
            ).orElseThrow()
        );
    }

    @Test
    void shouldPreserveUnknownTimestamp() {

        assertTrue(
            CountdownCalculator.remaining(
                null, clock
            ).isEmpty()
        );
    }

    @Test
    void shouldCalculateMultiDayCountdown() {

        Instant target = clock.instant()
            .plus(Duration.ofDays(3))
            .plus(Duration.ofHours(5));

        assertEquals(
            Duration.ofHours(77),
            CountdownCalculator.remaining(
                target, clock
            ).orElseThrow()
        );
    }

    @Test
    void shouldPreserveSubSecondPrecision() {

        assertEquals(
            Duration.ofMillis(500),
            CountdownCalculator.remaining(
                clock.instant().plusMillis(500),
                clock
            ).orElseThrow()
        );
    }
}
