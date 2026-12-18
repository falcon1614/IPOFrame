package com.ipoframe.ipocore.calendar.infrastructure.persistence.repository;

import com.ipoframe.ipocore.calendar.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.shared.persistence.WriteRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface OfferingEventRepository
        extends WriteRepository<OfferingEventEntity, UUID> {

    List<OfferingEventEntity>
        findByOffering_IdOrderByEventDateAscEventAtAscIdAsc(
            UUID offeringId
        );

    List<OfferingEventEntity>
        findByListing_IdOrderByEventDateAscEventAtAscIdAsc(
            UUID listingId
        );

    Page<OfferingEventEntity>
        findByEventType(
            String eventType,
            Pageable pageable
        );

    @EntityGraph(attributePaths = {
        "offering", "offering.company", "listing"
    })
    @Query("""
        SELECT e
        FROM OfferingEventEntity e
        WHERE e.eventAt >= :from
          AND e.eventAt < :to
          AND e.eventStatus IN :statuses
        ORDER BY e.eventAt ASC, e.id ASC
        """)
    Page<OfferingEventEntity> findTimedEvents(
        @Param("from") Instant from,
        @Param("to") Instant to,
        @Param("statuses")
            Collection<OfferingEventStatus> statuses,
        Pageable pageable
    );

    @EntityGraph(attributePaths = {
        "offering", "offering.company", "listing"
    })
    @Query("""
        SELECT e
        FROM OfferingEventEntity e
        WHERE e.eventDate >= :from
          AND e.eventDate < :to
          AND e.eventAt IS NULL
          AND e.eventStatus IN :statuses
        ORDER BY e.eventDate ASC, e.id ASC
        """)
    Page<OfferingEventEntity> findDateOnlyEvents(
        @Param("from") LocalDate from,
        @Param("to") LocalDate to,
        @Param("statuses")
            Collection<OfferingEventStatus> statuses,
        Pageable pageable
    );
}
