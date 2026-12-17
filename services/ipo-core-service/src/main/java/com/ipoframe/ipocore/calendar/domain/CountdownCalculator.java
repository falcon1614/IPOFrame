package com.ipoframe.ipocore.calendar.domain;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public final class CountdownCalculator {

    private CountdownCalculator() {
    }

    public static Optional<Duration> remaining(
        Instant target,
        Clock clock
    ) {

        Objects.requireNonNull(clock, "Clock is required");

        if (target == null) {
            return Optional.empty();
        }

        Duration remaining =
            Duration.between(clock.instant(), target);

        if (remaining.isNegative()) {
            return Optional.of(Duration.ZERO);
        }

        return Optional.of(remaining);
    }
}
