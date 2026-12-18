package com.ipoframe.ipocore.shared.persistence;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.CompanyEntity;
import com.ipoframe.ipocore.company.infrastructure.persistence.repository.CompanyRepository;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.offering.infrastructure.persistence.repository.*;
import com.ipoframe.ipocore.security.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.security.infrastructure.persistence.repository.SecurityRepository;
import com.ipoframe.ipocore.listing.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.listing.infrastructure.persistence.repository.ListingRepository;
import com.ipoframe.ipocore.calendar.infrastructure.persistence.entity.OfferingEventStatus;
import com.ipoframe.ipocore.calendar.infrastructure.persistence.repository.OfferingEventRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@Transactional
class FinancialRepositoryIntegrationTest {

    @Autowired
    private CompanyRepository companies;

    @Autowired
    private OfferingRepository offerings;

    @Autowired
    private SecurityRepository securities;

    @Autowired
    private OfferingSecurityRepository terms;

    @Autowired
    private ListingRepository listings;

    @Autowired
    private OfferingEventRepository events;

    @PersistenceContext
    private EntityManager em;

    private CompanyEntity company() {
        return companies.save(
            new CompanyEntity(
                "IPOFrame Financial Repo Test "
                    + UUID.randomUUID(),
                "Financial Repository Test",
                em.find(CountryEntity.class, "IN")
            )
        );
    }

    private CurrencyEntity inr() {
        return em.find(CurrencyEntity.class, "INR");
    }

    private OfferingEntity offering(CompanyEntity company) {
        var entity = new OfferingEntity(
            company,
            OfferingType.IPO,
            OfferingStatus.UPCOMING
        );

        entity.updateFinancials(
            inr(),
            new BigDecimal("10000000"),
            new BigDecimal("12000000")
        );

        return offerings.save(entity);
    }

    private SecurityEntity security(CompanyEntity company) {
        return securities.save(
            new SecurityEntity(
                company,
                SecurityType.COMMON_STOCK
            )
        );
    }

    private OfferingSecurityEntity offeringTerms() {
        var company = company();
        var entity = new OfferingSecurityEntity(
            offering(company),
            security(company)
        );

        entity.updatePricing(
            inr(),
            new BigDecimal("240"),
            new BigDecimal("250"),
            new BigDecimal("250")
        );

        entity.updateQuantities(
            new BigInteger("1000000"),
            new BigInteger("500000"),
            60L
        );

        return terms.save(entity);
    }

    private ListingEntity listing() {
        var exchange = em.createQuery("""
            SELECT e FROM ExchangeEntity e
            WHERE e.mic = 'XNSE'
            """, ExchangeEntity.class)
            .getSingleResult();

        return listings.save(
            new ListingEntity(offeringTerms(), exchange)
        );
    }

    @Test
    void shouldSaveAndRetrieveOffering() {
        var entity = offering(company());

        em.flush();
        em.clear();

        assertEquals(
            OfferingStatus.UPCOMING,
            offerings.findDetailedById(entity.getId())
                .orElseThrow().getStatus()
        );
    }

    @Test
    void shouldFindOfferingsByCompany() {
        var company = company();
        offering(company);

        em.flush();

        assertEquals(
            1,
            offerings.findByCompany_Id(
                company.getId(),
                PageRequest.of(0, 10)
            ).getTotalElements()
        );
    }

    @Test
    void shouldCountOfferingsByStatus() {
        long before = offerings.countByStatus(
            OfferingStatus.UPCOMING
        );

        offering(company());
        em.flush();

        assertEquals(
            before + 1,
            offerings.countByStatus(
                OfferingStatus.UPCOMING
            )
        );
    }

    @Test
    void shouldFilterIssueSizeByCurrency() {
        var entity = offering(company());
        em.flush();

        var result = offerings.findByIssueSizeRange(
            "INR",
            new BigDecimal("11000000"),
            new BigDecimal("13000000"),
            PageRequest.of(0, 10)
        );

        assertTrue(result.getTotalElements() >= 1);

        var wrongCurrency =
            offerings.findByIssueSizeRange(
                "USD",
                new BigDecimal("11000000"),
                new BigDecimal("13000000"),
                PageRequest.of(0, 100)
            );

        assertTrue(
            wrongCurrency.stream().noneMatch(
                o -> o.getId().equals(entity.getId())
            )
        );
    }

    @Test
    void shouldAggregateKnownIssueSizes() {
        var before = offerings.sumFinalIssueSize(
            "INR", OfferingStatus.UPCOMING
        );

        offering(company());
        em.flush();

        var after = offerings.sumFinalIssueSize(
            "INR", OfferingStatus.UPCOMING
        );

        var expected = (before == null
            ? BigDecimal.ZERO : before)
            .add(new BigDecimal("12000000"));

        assertEquals(0, expected.compareTo(after));
    }

    @Test
    void shouldFindCompanySecurities() {
        var company = company();
        security(company);
        em.flush();

        assertEquals(
            1,
            securities.findByCompany_Id(
                company.getId(),
                PageRequest.of(0, 10)
            ).getTotalElements()
        );
    }

    @Test
    void shouldRetrieveSecurityDetails() {
        var entity = security(company());

        em.flush();
        em.clear();

        assertTrue(
            securities.findDetailedById(
                entity.getId()
            ).isPresent()
        );
    }

    @Test
    void shouldReturnEmptyForUnknownIsin() {
        assertTrue(
            securities.findByIsin(
                "ZZ0000000000"
            ).isEmpty()
        );
    }

    @Test
    void shouldFindOfferingSecurityPair() {
        var entity = offeringTerms();
        em.flush();

        var result =
            terms.findByOffering_IdAndSecurity_Id(
                entity.getOffering().getId(),
                entity.getSecurity().getId()
            ).orElseThrow();

        assertEquals(entity.getId(), result.getId());
    }

    @Test
    void shouldRetrieveOfferingTerms() {
        var entity = offeringTerms();
        em.flush();

        assertEquals(
            1,
            terms.findByOffering_IdOrderByIdAsc(
                entity.getOffering().getId()
            ).size()
        );
    }

    @Test
    void shouldFindOverlappingPriceBands() {
        offeringTerms();
        em.flush();

        var result = terms.findOverlappingPriceBands(
            "INR",
            new BigDecimal("245"),
            new BigDecimal("260"),
            PageRequest.of(0, 10)
        );

        assertTrue(result.getTotalElements() >= 1);
    }

    @Test
    void shouldFindAffordableApplications() {
        offeringTerms();
        em.flush();

        var result = terms.findWithinApplicationBudget(
            "INR",
            new BigDecimal("15000"),
            PageRequest.of(0, 10)
        );

        assertTrue(result.getTotalElements() >= 1);
    }

    @Test
    void shouldFindListingByOffering() {
        var entity = listing();
        em.flush();

        assertEquals(
            1,
            listings.findByOffering_IdOrderByIdAsc(
                entity.getOffering().getId()
            ).size()
        );
    }

    @Test
    void shouldFindListingByExchangeAndTicker() {
        var entity = listing();

        String ticker = "TEST" +
            UUID.randomUUID().toString()
                .replace("-", "").substring(0, 12);

        entity.updateTicker(ticker);
        em.flush();

        var result =
            listings.findByExchange_MicAndTickerIgnoreCase(
                "XNSE",
                ticker.toLowerCase(java.util.Locale.ROOT)
            );

        assertEquals(1, result.size());
    }

    @Test
    void shouldFindListingDetails() {
        var entity = listing();

        em.flush();
        em.clear();

        assertTrue(
            listings.findDetailedById(
                entity.getId()
            ).isPresent()
        );
    }

    @Test
    void shouldExecuteTimedCalendarQuery() {
        var result = events.findTimedEvents(
            Instant.parse("2090-01-01T00:00:00Z"),
            Instant.parse("2090-02-01T00:00:00Z"),
            List.of(OfferingEventStatus.EXPECTED),
            PageRequest.of(0, 10)
        );

        assertNotNull(result);
    }

    @Test
    void shouldExecuteDateOnlyCalendarQuery() {
        var result = events.findDateOnlyEvents(
            LocalDate.of(2090, 1, 1),
            LocalDate.of(2090, 2, 1),
            List.of(OfferingEventStatus.EXPECTED),
            PageRequest.of(0, 10)
        );

        assertNotNull(result);
    }

    @Test
    void shouldNotExposeDeleteOperations() {
        for (Class<?> type : List.of(
            OfferingRepository.class,
            SecurityRepository.class,
            OfferingSecurityRepository.class,
            ListingRepository.class,
            OfferingEventRepository.class
        )) {
            assertFalse(
                Arrays.stream(type.getMethods())
                    .anyMatch(m ->
                        m.getName().startsWith("delete")
                    )
            );
        }
    }
}
