package com.ipoframe.ipocore.calendar.infrastructure.persistence;

import com.ipoframe.ipocore.calendar.domain.OfferingEventTypes;
import com.ipoframe.ipocore.calendar.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.company.infrastructure.persistence.entity.CompanyEntity;
import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.security.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.listing.infrastructure.persistence.entity.ListingEntity;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.*;

import jakarta.persistence.*;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@Transactional
class OfferingEventEntityMappingTest {

    @PersistenceContext
    private EntityManager entityManager;

    private OfferingEntity createOffering() {

        CountryEntity country =
            entityManager.find(CountryEntity.class, "IN");

        assertNotNull(country);

        CompanyEntity company = new CompanyEntity(
            "IPOFrame Calendar Test " + UUID.randomUUID(),
            "Calendar Test",
            country
        );

        entityManager.persist(company);

        OfferingEntity offering = new OfferingEntity(
            company,
            OfferingType.IPO,
            OfferingStatus.UPCOMING
        );

        entityManager.persist(offering);

        return offering;
    }

    private ListingEntity createListing(
        OfferingEntity offering
    ) {

        SecurityEntity security = new SecurityEntity(
            offering.getCompany(),
            SecurityType.COMMON_STOCK
        );

        entityManager.persist(security);

        OfferingSecurityEntity terms =
            new OfferingSecurityEntity(offering, security);

        entityManager.persist(terms);

        ExchangeEntity exchange =
            entityManager.createQuery(
                """
                SELECT e FROM ExchangeEntity e
                WHERE e.mic = :mic
                """,
                ExchangeEntity.class
            )
            .setParameter("mic", "XNSE")
            .getSingleResult();

        ListingEntity listing =
            new ListingEntity(terms, exchange);

        listing.updateTicker("IPOCALTEST");

        entityManager.persist(listing);

        return listing;
    }

    private OfferingEventEntity createDateOnlyEvent() {

        OfferingEventEntity event =
            new OfferingEventEntity(
                createOffering(),
                null,
                OfferingEventTypes.SUBSCRIPTION_OPEN,
                LocalDate.of(2026, 12, 21),
                null,
                "Asia/Kolkata"
            );

        entityManager.persist(event);

        return event;
    }

    private OfferingEventEntity reload(
        OfferingEventEntity event
    ) {

        entityManager.flush();

        UUID id = event.getId();

        entityManager.clear();

        return entityManager.find(
            OfferingEventEntity.class, id
        );
    }

    private void assertSqlState(
        Throwable error,
        String expected
    ) {

        Throwable current = error;

        while (current != null) {

            if (current instanceof SQLException sql) {

                assertEquals(expected, sql.getSQLState());

                return;
            }

            current = current.getCause();
        }

        fail("No SQLException found in exception chain");
    }

    @Test
    void shouldPersistDateOnlyEvent() {

        OfferingEventEntity loaded =
            reload(createDateOnlyEvent());

        assertNotNull(loaded.getId());

        assertEquals(
            LocalDate.of(2026, 12, 21),
            loaded.getEventDate()
        );

        assertNull(loaded.getEventAt());
        assertNull(loaded.getListing());
    }

    @Test
    void shouldPersistExactTimestamp() {

        Instant timestamp =
            Instant.parse("2026-12-21T04:30:00.123456Z");

        OfferingEventEntity event =
            new OfferingEventEntity(
                createOffering(),
                null,
                OfferingEventTypes.SUBSCRIPTION_OPEN,
                LocalDate.of(2026, 12, 21),
                timestamp,
                "Asia/Kolkata"
            );

        entityManager.persist(event);

        OfferingEventEntity loaded = reload(event);

        assertEquals(timestamp, loaded.getEventAt());

        assertEquals(
            "Asia/Kolkata",
            loaded.getEventTimezone()
        );
    }

    @Test
    void shouldPersistTimestampWithoutLocalDate() {

        Instant timestamp =
            Instant.parse("2026-12-21T04:30:00Z");

        OfferingEventEntity event =
            new OfferingEventEntity(
                createOffering(),
                null,
                OfferingEventTypes.PRICING,
                null,
                timestamp,
                null
            );

        entityManager.persist(event);

        OfferingEventEntity loaded = reload(event);

        assertNull(loaded.getEventDate());
        assertEquals(timestamp, loaded.getEventAt());
    }

    @Test
    void shouldDefaultToExpectedStatus() {

        OfferingEventEntity loaded =
            reload(createDateOnlyEvent());

        assertEquals(
            OfferingEventStatus.EXPECTED,
            loaded.getEventStatus()
        );
    }

    @Test
    void shouldUpdateEventStatus() {

        OfferingEventEntity event =
            createDateOnlyEvent();

        event.updateStatus(
            OfferingEventStatus.CONFIRMED
        );

        OfferingEventEntity loaded = reload(event);

        assertEquals(
            OfferingEventStatus.CONFIRMED,
            loaded.getEventStatus()
        );
    }

    @Test
    void shouldUpdateEventSchedule() {

        OfferingEventEntity event =
            createDateOnlyEvent();

        event.updateSchedule(
            LocalDate.of(2026, 12, 23),
            Instant.parse("2026-12-23T04:30:00Z"),
            "Asia/Kolkata"
        );

        OfferingEventEntity loaded = reload(event);

        assertEquals(
            LocalDate.of(2026, 12, 23),
            loaded.getEventDate()
        );

        assertEquals(
            Instant.parse("2026-12-23T04:30:00Z"),
            loaded.getEventAt()
        );
    }

    @Test
    void shouldPreserveStateAfterInvalidScheduleUpdate() {

        OfferingEventEntity event =
            createDateOnlyEvent();

        assertThrows(
            IllegalArgumentException.class,
            () -> event.updateSchedule(
                null, null, null
            )
        );

        assertEquals(
            LocalDate.of(2026, 12, 21),
            event.getEventDate()
        );
    }

    @Test
    void shouldPersistListingSpecificEvent() {

        OfferingEntity offering = createOffering();

        ListingEntity listing = createListing(offering);

        OfferingEventEntity event =
            new OfferingEventEntity(
                offering,
                listing,
                OfferingEventTypes.LISTING,
                LocalDate.of(2026, 12, 28),
                null,
                "Asia/Kolkata"
            );

        entityManager.persist(event);

        UUID listingId = listing.getId();

        OfferingEventEntity loaded = reload(event);

        assertEquals(
            listingId,
            loaded.getListing().getId()
        );

        assertEquals(
            loaded.getOffering().getId(),
            loaded.getListing().getOffering().getId()
        );
    }

    @Test
    void shouldRejectListingFromDifferentOffering() {

        OfferingEntity offeringA = createOffering();

        ListingEntity listingB =
            createListing(createOffering());

        assertThrows(
            IllegalArgumentException.class,
            () -> new OfferingEventEntity(
                offeringA,
                listingB,
                OfferingEventTypes.LISTING,
                LocalDate.of(2026, 12, 28),
                null,
                "Asia/Kolkata"
            )
        );
    }

    @Test
    void shouldSupportCustomEventType() {

        OfferingEventEntity event =
            createDateOnlyEvent();

        event.updateEventType("custom_market_event");

        OfferingEventEntity loaded = reload(event);

        assertEquals(
            "CUSTOM_MARKET_EVENT",
            loaded.getEventType()
        );
    }

    @Test
    void shouldRejectInvalidEventType() {

        OfferingEventEntity event =
            createDateOnlyEvent();

        assertThrows(
            IllegalArgumentException.class,
            () -> event.updateEventType("invalid event!")
        );
    }

    @Test
    void shouldPersistEventDescription() {

        OfferingEventEntity event =
            createDateOnlyEvent();

        event.updateDescription(
            "Illustrative subscription opening"
        );

        OfferingEventEntity loaded = reload(event);

        assertEquals(
            "Illustrative subscription opening",
            loaded.getDescription()
        );
    }

    @Test
    void shouldLoadDatabaseGeneratedTimestamps() {

        OfferingEventEntity event =
            createDateOnlyEvent();

        entityManager.flush();
        entityManager.refresh(event);

        assertNotNull(event.getCreatedAt());
        assertNotNull(event.getUpdatedAt());
    }

    @Test
    void shouldEnforceCompositeListingForeignKey() {

        OfferingEntity offeringA = createOffering();

        ListingEntity listingB =
            createListing(createOffering());

        entityManager.flush();

        PersistenceException error = assertThrows(
            PersistenceException.class,
            () -> entityManager.createNativeQuery(
                """
                INSERT INTO core.offering_events
                    (
                        offering_id,
                        listing_id,
                        event_type,
                        event_date
                    )
                VALUES
                    (
                        :offering,
                        :listing,
                        'LISTING',
                        DATE '2026-12-28'
                    )
                """
            )
            .setParameter("offering", offeringA.getId())
            .setParameter("listing", listingB.getId())
            .executeUpdate()
        );

        assertSqlState(error, "23503");
    }

    @Test
    void shouldEnforceRequiredScheduleInDatabase() {

        OfferingEntity offering = createOffering();

        entityManager.flush();

        PersistenceException error = assertThrows(
            PersistenceException.class,
            () -> entityManager.createNativeQuery(
                """
                INSERT INTO core.offering_events
                    (offering_id, event_type)
                VALUES
                    (:offering, 'SUBSCRIPTION_OPEN')
                """
            )
            .setParameter("offering", offering.getId())
            .executeUpdate()
        );

        assertSqlState(error, "23514");
    }
}
