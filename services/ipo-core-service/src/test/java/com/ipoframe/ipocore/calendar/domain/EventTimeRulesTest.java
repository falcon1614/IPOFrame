package com.ipoframe.ipocore.calendar.domain;

import org.junit.jupiter.api.Test;

import java.time.*;

import static org.junit.jupiter.api.Assertions.*;

class EventTimeRulesTest {

    @Test
    void shouldAcceptValidTimezone() {

        assertEquals(
            ZoneId.of("Asia/Kolkata"),
            EventTimeRules.parseTimezone("Asia/Kolkata")
        );
    }

    @Test
    void shouldRejectInvalidTimezone() {

        assertThrows(
            IllegalArgumentException.class,
            () -> EventTimeRules.parseTimezone("Invalid/Market")
        );
    }

    @Test
    void shouldConvertIndianLocalTimeToUtc() {

        Instant result = EventTimeRules.resolveLocalTime(
            LocalDateTime.of(2026, 12, 21, 10, 0),
            ZoneId.of("Asia/Kolkata")
        );

        assertEquals(
            Instant.parse("2026-12-21T04:30:00Z"),
            result
        );
    }

    @Test
    void shouldHandleNewYorkSummerTime() {

        Instant result = EventTimeRules.resolveLocalTime(
            LocalDateTime.of(2026, 7, 15, 9, 30),
            ZoneId.of("America/New_York")
        );

        assertEquals(
            Instant.parse("2026-07-15T13:30:00Z"),
            result
        );
    }

    @Test
    void shouldHandleNewYorkWinterTime() {

        Instant result = EventTimeRules.resolveLocalTime(
            LocalDateTime.of(2026, 12, 15, 9, 30),
            ZoneId.of("America/New_York")
        );

        assertEquals(
            Instant.parse("2026-12-15T14:30:00Z"),
            result
        );
    }

    @Test
    void shouldRejectNonexistentDstTime() {

        assertThrows(
            IllegalArgumentException.class,
            () -> EventTimeRules.resolveLocalTime(
                LocalDateTime.of(2026, 3, 8, 2, 30),
                ZoneId.of("America/New_York")
            )
        );
    }

    @Test
    void shouldRejectAmbiguousDstTime() {

        assertThrows(
            IllegalArgumentException.class,
            () -> EventTimeRules.resolveLocalTime(
                LocalDateTime.of(2026, 11, 1, 1, 30),
                ZoneId.of("America/New_York")
            )
        );
    }

    @Test
    void shouldResolveOverlapUsingExplicitOffset() {

        LocalDateTime local =
            LocalDateTime.of(2026, 11, 1, 1, 30);

        ZoneId zone = ZoneId.of("America/New_York");

        Instant first = EventTimeRules.resolveLocalTime(
            local, zone, ZoneOffset.of("-04:00")
        );

        Instant second = EventTimeRules.resolveLocalTime(
            local, zone, ZoneOffset.of("-05:00")
        );

        assertEquals(
            Instant.parse("2026-11-01T05:30:00Z"),
            first
        );

        assertEquals(
            Instant.parse("2026-11-01T06:30:00Z"),
            second
        );
    }

    @Test
    void shouldRejectInvalidExplicitOffset() {

        assertThrows(
            IllegalArgumentException.class,
            () -> EventTimeRules.resolveLocalTime(
                LocalDateTime.of(2026, 11, 1, 1, 30),
                ZoneId.of("America/New_York"),
                ZoneOffset.of("+05:30")
            )
        );
    }

    @Test
    void shouldAcceptDateOnlySchedule() {

        assertDoesNotThrow(
            () -> EventTimeRules.validateSchedule(
                LocalDate.of(2026, 12, 21),
                null,
                null
            )
        );
    }

    @Test
    void shouldAcceptTimestampOnlySchedule() {

        assertDoesNotThrow(
            () -> EventTimeRules.validateSchedule(
                null,
                Instant.parse("2026-12-21T04:30:00Z"),
                null
            )
        );
    }

    @Test
    void shouldRejectMissingSchedule() {

        assertThrows(
            IllegalArgumentException.class,
            () -> EventTimeRules.validateSchedule(
                null, null, null
            )
        );
    }

    @Test
    void shouldRejectConflictingDateAndTimestamp() {

        assertThrows(
            IllegalArgumentException.class,
            () -> EventTimeRules.validateSchedule(
                LocalDate.of(2026, 12, 22),
                Instant.parse("2026-12-21T04:30:00Z"),
                "Asia/Kolkata"
            )
        );
    }

    @Test
    void shouldAcceptDateAcrossUtcBoundary() {

        assertDoesNotThrow(
            () -> EventTimeRules.validateSchedule(
                LocalDate.of(2026, 12, 22),
                Instant.parse("2026-12-21T20:00:00Z"),
                "Asia/Kolkata"
            )
        );
    }

    @Test
    void shouldRejectMissingTimezoneForCombinedSchedule() {

        assertThrows(
            IllegalArgumentException.class,
            () -> EventTimeRules.validateSchedule(
                LocalDate.of(2026, 12, 21),
                Instant.parse("2026-12-21T04:30:00Z"),
                null
            )
        );
    }

    @Test
    void shouldRejectExcessTimestampPrecision() {

        assertThrows(
            IllegalArgumentException.class,
            () -> EventTimeRules.validateSchedule(
                null,
                Instant.parse(
                    "2026-12-21T04:30:00.123456789Z"
                ),
                null
            )
        );
    }
}
