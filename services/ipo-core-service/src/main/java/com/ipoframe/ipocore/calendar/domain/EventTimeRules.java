package com.ipoframe.ipocore.calendar.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.DateTimeException;
import java.util.List;
import java.util.Objects;

public final class EventTimeRules {

    private EventTimeRules() {
    }

    public static ZoneId parseTimezone(String timezone) {

        if (timezone == null || timezone.isBlank()) {
            throw new IllegalArgumentException(
                "Timezone is required"
            );
        }

        String normalized = timezone.strip();

        if (!ZoneId.getAvailableZoneIds().contains(normalized)) {
            throw new IllegalArgumentException(
                "Unsupported timezone: " + normalized
            );
        }

        try {
            return ZoneId.of(normalized);
        } catch (DateTimeException ex) {
            throw new IllegalArgumentException(
                "Invalid timezone: " + normalized, ex
            );
        }
    }

    public static Instant resolveLocalTime(
        LocalDateTime localDateTime,
        ZoneId zone
    ) {

        Objects.requireNonNull(
            localDateTime, "Local date-time is required"
        );

        Objects.requireNonNull(
            zone, "Timezone is required"
        );

        List<ZoneOffset> offsets =
            zone.getRules().getValidOffsets(localDateTime);

        if (offsets.isEmpty()) {

            throw new IllegalArgumentException(
                "Local time does not exist due to timezone transition"
            );
        }

        if (offsets.size() != 1) {

            throw new IllegalArgumentException(
                "Ambiguous local time requires an explicit offset"
            );
        }

        return localDateTime.toInstant(offsets.getFirst());
    }

    public static Instant resolveLocalTime(
        LocalDateTime localDateTime,
        ZoneId zone,
        ZoneOffset offset
    ) {

        Objects.requireNonNull(localDateTime);
        Objects.requireNonNull(zone);
        Objects.requireNonNull(offset);

        if (!zone.getRules()
                .getValidOffsets(localDateTime)
                .contains(offset)) {

            throw new IllegalArgumentException(
                "Offset is invalid for this local time and timezone"
            );
        }

        return localDateTime.toInstant(offset);
    }

    public static void validateSchedule(
        LocalDate eventDate,
        Instant eventAt,
        String timezone
    ) {

        if (eventDate == null && eventAt == null) {

            throw new IllegalArgumentException(
                "An event requires a date or timestamp"
            );
        }

        ZoneId zone = timezone == null
            ? null
            : parseTimezone(timezone);

        if (eventAt != null
                && eventAt.getNano() % 1000 != 0) {

            throw new IllegalArgumentException(
                "Timestamp exceeds PostgreSQL microsecond precision"
            );
        }

        if (eventDate != null && eventAt != null) {

            if (zone == null) {

                throw new IllegalArgumentException(
                    "Timezone is required to compare date and timestamp"
                );
            }

            LocalDate actualDate =
                eventAt.atZone(zone).toLocalDate();

            if (!eventDate.equals(actualDate)) {

                throw new IllegalArgumentException(
                    "Event date conflicts with timestamp in its timezone"
                );
            }
        }
    }
}
