package com.ipoframe.ipocore.discovery.application;

import com.ipoframe.ipocore.discovery.api.dto.DiscoveryDtos.Event;
import com.ipoframe.ipocore.calendar.infrastructure.persistence.entity.OfferingEventStatus;
import com.ipoframe.ipocore.calendar.infrastructure.persistence.repository.OfferingEventRepository;
import com.ipoframe.ipocore.shared.web.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CalendarDiscoveryService {

    private final OfferingEventRepository events;

    public CalendarDiscoveryService(
        OfferingEventRepository events
    ) {
        this.events = events;
    }

    public record CalendarResponse(
        LocalDate from,
        LocalDate toExclusive,
        String timezone,
        Instant serverTime,
        PageResponse<Event> timedEvents,
        PageResponse<Event> dateOnlyEvents
    ) {}

    public CalendarResponse calendar(
        LocalDate from,
        LocalDate to,
        String timezone,
        int page,
        int size
    ) {
        long days = ChronoUnit.DAYS.between(from, to);

        if (days < 1 || days > 92) {
            throw new IllegalArgumentException(
                "Calendar range must be 1 to 92 days"
            );
        }

        ZoneId zone;

        try {
            zone = ZoneId.of(timezone);
        } catch (DateTimeException ex) {
            throw new IllegalArgumentException(
                "Invalid timezone"
            );
        }

        Instant start = from.atStartOfDay(zone).toInstant();
        Instant end = to.atStartOfDay(zone).toInstant();

        var pageable = ApiParameters.page(
            page, size, Sort.unsorted()
        );

        var statuses = List.of(
            OfferingEventStatus.EXPECTED,
            OfferingEventStatus.CONFIRMED,
            OfferingEventStatus.COMPLETED
        );

        return new CalendarResponse(
            from,
            to,
            zone.getId(),
            Instant.now(),
            PageResponse.from(
                events.findTimedEvents(
                    start, end, statuses, pageable
                ).map(DiscoveryMapper::event)
            ),
            PageResponse.from(
                events.findDateOnlyEvents(
                    from, to, statuses, pageable
                ).map(DiscoveryMapper::event)
            )
        );
    }
}
