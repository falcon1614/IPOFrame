package com.ipoframe.ipocore.calendar.infrastructure.persistence.entity;

import com.ipoframe.ipocore.calendar.domain.EventTimeRules;
import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.OfferingEntity;
import com.ipoframe.ipocore.listing.infrastructure.persistence.entity.ListingEntity;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import java.util.Locale;

@Entity
@Table(name = "offering_events", schema = "core")
public class OfferingEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(
        name = "id",
        nullable = false,
        updatable = false
    )
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "offering_id",
        nullable = false,
        updatable = false
    )
    private OfferingEntity offering;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "listing_id",
        updatable = false
    )
    private ListingEntity listing;

    @Column(
        name = "event_type",
        nullable = false,
        length = 50
    )
    private String eventType;

    @Column(name = "event_date")
    private LocalDate eventDate;

    @Column(name = "event_at")
    private Instant eventAt;

    @Column(name = "event_timezone", length = 100)
    private String eventTimezone;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "event_status",
        nullable = false,
        length = 30
    )
    private OfferingEventStatus eventStatus;

    @Column(
        name = "description",
        columnDefinition = "text"
    )
    private String description;

    @Column(
        name = "created_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private Instant createdAt;

    @Column(
        name = "updated_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private Instant updatedAt;

    protected OfferingEventEntity() {
    }

    public OfferingEventEntity(
        OfferingEntity offering,
        ListingEntity listing,
        String eventType,
        LocalDate eventDate,
        Instant eventAt,
        String eventTimezone
    ) {

        this.offering = Objects.requireNonNull(
            offering, "Offering is required"
        );

        if (listing != null) {

            UUID offeringId = offering.getId();

            UUID listingOfferingId =
                listing.getOffering().getId();

            if (offeringId == null
                    || !offeringId.equals(listingOfferingId)) {

                throw new IllegalArgumentException(
                    "Listing must belong to the same offering"
                );
            }
        }

        this.listing = listing;

        updateEventType(eventType);

        updateSchedule(
            eventDate,
            eventAt,
            eventTimezone
        );

        this.eventStatus = OfferingEventStatus.EXPECTED;
    }

    public void updateEventType(String eventType) {

        if (eventType == null || eventType.isBlank()) {

            throw new IllegalArgumentException(
                "Event type is required"
            );
        }

        String normalized = eventType
            .strip()
            .toUpperCase(Locale.ROOT);

        if (!normalized.matches("[A-Z][A-Z0-9_]{0,49}")) {

            throw new IllegalArgumentException(
                "Invalid event type code"
            );
        }

        this.eventType = normalized;
    }

    public void updateSchedule(
        LocalDate eventDate,
        Instant eventAt,
        String eventTimezone
    ) {

        String normalizedTimezone = eventTimezone == null
            ? null
            : EventTimeRules.parseTimezone(eventTimezone).getId();

        if (normalizedTimezone != null
                && normalizedTimezone.length() > 100) {

            throw new IllegalArgumentException(
                "Timezone exceeds supported length"
            );
        }

        EventTimeRules.validateSchedule(
            eventDate,
            eventAt,
            normalizedTimezone
        );

        this.eventDate = eventDate;
        this.eventAt = eventAt;
        this.eventTimezone = normalizedTimezone;
    }

    public void updateStatus(OfferingEventStatus status) {

        this.eventStatus = Objects.requireNonNull(
            status, "Event status is required"
        );
    }

    public void updateDescription(String description) {

        this.description = description == null
            || description.isBlank()
            ? null
            : description.strip();
    }

    public UUID getId() {
        return id;
    }

    public OfferingEntity getOffering() {
        return offering;
    }

    public ListingEntity getListing() {
        return listing;
    }

    public String getEventType() {
        return eventType;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public Instant getEventAt() {
        return eventAt;
    }

    public String getEventTimezone() {
        return eventTimezone;
    }

    public OfferingEventStatus getEventStatus() {
        return eventStatus;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
