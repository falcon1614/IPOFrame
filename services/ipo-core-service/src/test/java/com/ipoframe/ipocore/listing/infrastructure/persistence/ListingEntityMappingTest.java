package com.ipoframe.ipocore.listing.infrastructure.persistence;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.CompanyEntity;
import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.security.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.listing.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@Transactional
class ListingEntityMappingTest {

    @PersistenceContext
    private EntityManager entityManager;

    private CompanyEntity createCompany() {

        CountryEntity country =
            entityManager.find(CountryEntity.class, "IN");

        assertNotNull(country);

        CompanyEntity company = new CompanyEntity(
            "IPOFrame Listing Test " + UUID.randomUUID(),
            "Listing Test",
            country
        );

        entityManager.persist(company);

        return company;
    }

    private OfferingEntity createOffering(
        CompanyEntity company
    ) {

        OfferingEntity offering = new OfferingEntity(
            company,
            OfferingType.IPO,
            OfferingStatus.UPCOMING
        );

        entityManager.persist(offering);

        return offering;
    }

    private SecurityEntity createSecurity(
        CompanyEntity company
    ) {

        SecurityEntity security = new SecurityEntity(
            company,
            SecurityType.COMMON_STOCK
        );

        entityManager.persist(security);

        return security;
    }

    private CurrencyEntity currency(String code) {

        CurrencyEntity currency =
            entityManager.find(CurrencyEntity.class, code);

        assertNotNull(currency);

        return currency;
    }

    private ExchangeEntity exchange(String mic) {

        return entityManager.createQuery(
            """
            SELECT e FROM ExchangeEntity e
            WHERE e.mic = :mic
            """,
            ExchangeEntity.class
        )
        .setParameter("mic", mic)
        .getSingleResult();
    }

    private OfferingSecurityEntity createTerms() {

        CompanyEntity company = createCompany();

        OfferingEntity offering = createOffering(company);

        SecurityEntity security = createSecurity(company);

        OfferingSecurityEntity terms =
            new OfferingSecurityEntity(offering, security);

        terms.updatePricing(
            currency("INR"),
            new BigDecimal("240"),
            new BigDecimal("250"),
            new BigDecimal("250")
        );

        terms.updateQuantities(
            new BigInteger("10000000"),
            new BigInteger("5000000"),
            60L
        );

        entityManager.persist(terms);

        return terms;
    }

    private ListingEntity createListing(
        OfferingSecurityEntity terms,
        String mic
    ) {

        ListingEntity listing =
            new ListingEntity(terms, exchange(mic));

        listing.updateTicker("IPOFTEST");

        entityManager.persist(listing);

        return listing;
    }

    @Test
    void shouldPersistOfferingSecurity() {

        OfferingSecurityEntity terms = createTerms();

        entityManager.flush();

        UUID id = terms.getId();

        entityManager.clear();

        OfferingSecurityEntity loaded =
            entityManager.find(OfferingSecurityEntity.class, id);

        assertNotNull(loaded);

        assertEquals(
            loaded.getOffering().getCompany().getId(),
            loaded.getCompany().getId()
        );

        assertEquals(
            loaded.getSecurity().getCompany().getId(),
            loaded.getCompany().getId()
        );

        assertEquals(
            0,
            new BigDecimal("250")
                .compareTo(loaded.getFinalOfferPrice())
        );
    }

    @Test
    void shouldRejectCrossCompanyAssociation() {

        OfferingEntity offering =
            createOffering(createCompany());

        SecurityEntity security =
            createSecurity(createCompany());

        assertThrows(
            IllegalArgumentException.class,
            () -> new OfferingSecurityEntity(offering, security)
        );
    }

    @Test
    void shouldRejectInvalidPriceBand() {

        OfferingSecurityEntity terms = createTerms();

        assertThrows(
            IllegalArgumentException.class,
            () -> terms.updatePricing(
                currency("INR"),
                new BigDecimal("300"),
                new BigDecimal("200"),
                null
            )
        );

        assertEquals(
            0,
            new BigDecimal("240")
                .compareTo(terms.getPriceMin())
        );
    }

    @Test
    void shouldRejectNegativeQuantity() {

        OfferingSecurityEntity terms = createTerms();

        assertThrows(
            IllegalArgumentException.class,
            () -> terms.updateQuantities(
                BigInteger.valueOf(-1),
                BigInteger.ZERO,
                60L
            )
        );
    }

    @Test
    void shouldRejectInvalidLotSize() {

        OfferingSecurityEntity terms = createTerms();

        assertThrows(
            IllegalArgumentException.class,
            () -> terms.updateQuantities(
                BigInteger.TEN,
                BigInteger.ZERO,
                0L
            )
        );
    }

    @Test
    void shouldPreserveLargeShareQuantity() {

        OfferingSecurityEntity terms = createTerms();

        BigInteger quantity =
            new BigInteger("999999999999999999999999");

        terms.updateQuantities(quantity, null, 60L);

        entityManager.flush();

        UUID id = terms.getId();

        entityManager.clear();

        OfferingSecurityEntity loaded =
            entityManager.find(OfferingSecurityEntity.class, id);

        assertEquals(quantity, loaded.getPrimaryQuantity());
        assertNull(loaded.getSecondaryQuantity());
    }

    @Test
    void shouldRejectDuplicateOfferingSecurity() {

        OfferingSecurityEntity terms = createTerms();

        entityManager.flush();

        OfferingSecurityEntity duplicate =
            new OfferingSecurityEntity(
                terms.getOffering(),
                terms.getSecurity()
            );

        assertThrows(
            PersistenceException.class,
            () -> {
                entityManager.persist(duplicate);
                entityManager.flush();
            }
        );
    }

    @Test
    void shouldPersistListing() {

        OfferingSecurityEntity terms = createTerms();

        ListingEntity listing =
            createListing(terms, "XNSE");

        entityManager.flush();

        UUID id = listing.getId();
        UUID termsId = terms.getId();

        entityManager.clear();

        ListingEntity loaded =
            entityManager.find(ListingEntity.class, id);

        assertNotNull(loaded);
        assertEquals("XNSE", loaded.getExchange().getMic());
        assertEquals("IPOFTEST", loaded.getTicker());
        assertEquals(ListingStatus.EXPECTED, loaded.getListingStatus());
        assertEquals(termsId, loaded.getOfferingSecurity().getId());
    }

    @Test
    void shouldSupportMultipleExchangeListings() {

        OfferingSecurityEntity terms = createTerms();

        ListingEntity nse = createListing(terms, "XNSE");
        ListingEntity bse = createListing(terms, "XBOM");

        entityManager.flush();

        Long count = entityManager.createQuery(
            """
            SELECT COUNT(l) FROM ListingEntity l
            WHERE l.offeringSecurity.id = :id
            """,
            Long.class
        )
        .setParameter("id", terms.getId())
        .getSingleResult();

        assertEquals(2L, count);
        assertNotEquals(nse.getId(), bse.getId());
    }

    @Test
    void shouldRejectDuplicateExchangeListing() {

        OfferingSecurityEntity terms = createTerms();

        createListing(terms, "XNSE");

        entityManager.flush();

        assertThrows(
            PersistenceException.class,
            () -> {
                createListing(terms, "XNSE");
                entityManager.flush();
            }
        );
    }

    @Test
    void shouldUpdateListingStatusAndPrice() {

        ListingEntity listing =
            createListing(createTerms(), "XNSE");

        listing.updateStatus(ListingStatus.LISTED);

        listing.updateListingPrice(
            currency("INR"),
            new BigDecimal("300.125")
        );

        entityManager.flush();

        UUID id = listing.getId();

        entityManager.clear();

        ListingEntity loaded =
            entityManager.find(ListingEntity.class, id);

        assertEquals(
            ListingStatus.LISTED,
            loaded.getListingStatus()
        );

        assertEquals(
            0,
            new BigDecimal("300.125")
                .compareTo(loaded.getListingPrice())
        );
    }

    @Test
    void shouldPreserveDateOnlySchedule() {

        ListingEntity listing =
            createListing(createTerms(), "XNSE");

        LocalDate expected = LocalDate.of(2026, 12, 21);
        LocalDate actual = LocalDate.of(2026, 12, 22);

        listing.updateSchedule(expected, actual);

        entityManager.flush();

        UUID id = listing.getId();

        entityManager.clear();

        ListingEntity loaded =
            entityManager.find(ListingEntity.class, id);

        assertEquals(expected, loaded.getExpectedListingDate());
        assertEquals(actual, loaded.getActualListingDate());
    }

    @Test
    void shouldRejectListingPriceWithoutCurrency() {

        ListingEntity listing =
            createListing(createTerms(), "XNSE");

        assertThrows(
            IllegalArgumentException.class,
            () -> listing.updateListingPrice(
                null,
                new BigDecimal("300")
            )
        );
    }

    @Test
    void shouldEnforceCompositeCompanyForeignKey() {

        OfferingSecurityEntity terms = createTerms();

        SecurityEntity unrelatedSecurity =
            createSecurity(createCompany());

        entityManager.flush();

        assertThrows(
            PersistenceException.class,
            () -> entityManager.createNativeQuery(
                """
                INSERT INTO core.offering_securities
                    (offering_id, security_id, company_id)
                VALUES
                    (:offering, :security, :company)
                """
            )
            .setParameter("offering", terms.getOffering().getId())
            .setParameter("security", unrelatedSecurity.getId())
            .setParameter("company", terms.getCompany().getId())
            .executeUpdate()
        );
    }

    @Test
    void shouldEnforceCompositeListingForeignKey() {

        OfferingSecurityEntity terms = createTerms();

        OfferingEntity unrelatedOffering =
            createOffering(createCompany());

        ExchangeEntity exchange = exchange("XNSE");

        entityManager.flush();

        assertThrows(
            PersistenceException.class,
            () -> entityManager.createNativeQuery(
                """
                INSERT INTO core.listings
                    (
                        offering_security_id,
                        offering_id,
                        security_id,
                        exchange_id
                    )
                VALUES
                    (:terms, :offering, :security, :exchange)
                """
            )
            .setParameter("terms", terms.getId())
            .setParameter("offering", unrelatedOffering.getId())
            .setParameter("security", terms.getSecurity().getId())
            .setParameter("exchange", exchange.getId())
            .executeUpdate()
        );
    }

    @Test
    void shouldLoadDatabaseGeneratedTimestamps() {

        OfferingSecurityEntity terms = createTerms();

        ListingEntity listing = createListing(terms, "XNSE");

        entityManager.flush();

        entityManager.refresh(terms);
        entityManager.refresh(listing);

        assertNotNull(terms.getCreatedAt());
        assertNotNull(terms.getUpdatedAt());
        assertNotNull(listing.getCreatedAt());
        assertNotNull(listing.getUpdatedAt());
    }
}
