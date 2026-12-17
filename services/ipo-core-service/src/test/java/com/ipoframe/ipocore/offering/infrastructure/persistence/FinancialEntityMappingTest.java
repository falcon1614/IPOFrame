package com.ipoframe.ipocore.offering.infrastructure.persistence;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.CompanyEntity;
import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.security.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CountryEntity;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CurrencyEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@Transactional
class FinancialEntityMappingTest {

    @PersistenceContext
    private EntityManager entityManager;

    private CompanyEntity createCompany() {

        CountryEntity country = entityManager.find(
            CountryEntity.class, "IN"
        );

        assertNotNull(country);

        CompanyEntity company = new CompanyEntity(
            "IPOFrame Financial Test " + UUID.randomUUID(),
            "Financial Test",
            country
        );

        entityManager.persist(company);

        return company;
    }

    private CurrencyEntity currency(String code) {

        CurrencyEntity currency = entityManager.find(
            CurrencyEntity.class, code
        );

        assertNotNull(currency);

        return currency;
    }

    private OfferingEntity createOffering() {

        return new OfferingEntity(
            createCompany(),
            OfferingType.IPO,
            OfferingStatus.ANNOUNCED
        );
    }

    private SecurityEntity createSecurity() {

        return new SecurityEntity(
            createCompany(),
            SecurityType.COMMON_STOCK
        );
    }

    @Test
    void shouldPersistOffering() {

        OfferingEntity offering = createOffering();

        UUID companyId = offering.getCompany().getId();

        entityManager.persist(offering);
        entityManager.flush();

        UUID id = offering.getId();

        entityManager.clear();

        OfferingEntity loaded = entityManager.find(
            OfferingEntity.class, id
        );

        assertNotNull(loaded);
        assertEquals(OfferingType.IPO, loaded.getOfferingType());
        assertEquals(OfferingStatus.ANNOUNCED, loaded.getStatus());
        assertEquals(companyId, loaded.getCompany().getId());
    }

    @Test
    void shouldPreserveLargeFinancialAmounts() {

        OfferingEntity offering = createOffering();

        BigDecimal amount =
            new BigDecimal("1234567890123456789012.12345678");

        offering.updateFinancials(
            currency("INR"),
            amount,
            null
        );

        entityManager.persist(offering);
        entityManager.flush();

        UUID id = offering.getId();

        entityManager.clear();

        OfferingEntity loaded = entityManager.find(
            OfferingEntity.class, id
        );

        assertEquals(
            0,
            amount.compareTo(loaded.getEstimatedIssueSize())
        );
    }

    @Test
    void shouldPreserveUnknownFinalIssueSize() {

        OfferingEntity offering = createOffering();

        offering.updateFinancials(
            currency("INR"),
            new BigDecimal("5000000000"),
            null
        );

        entityManager.persist(offering);
        entityManager.flush();

        UUID id = offering.getId();

        entityManager.clear();

        OfferingEntity loaded = entityManager.find(
            OfferingEntity.class, id
        );

        assertNull(loaded.getFinalIssueSize());
    }

    @Test
    void shouldRejectNegativeIssueSize() {

        OfferingEntity offering = createOffering();

        assertThrows(
            IllegalArgumentException.class,
            () -> offering.updateFinancials(
                currency("INR"),
                new BigDecimal("-100"),
                null
            )
        );
    }

    @Test
    void shouldRejectMissingCurrency() {

        OfferingEntity offering = createOffering();

        assertThrows(
            IllegalArgumentException.class,
            () -> offering.updateFinancials(
                null,
                new BigDecimal("100"),
                null
            )
        );
    }

    @Test
    void shouldUpdateOfferingStatus() {

        OfferingEntity offering = createOffering();

        entityManager.persist(offering);
        entityManager.flush();

        offering.updateStatus(OfferingStatus.OPEN);

        entityManager.flush();

        UUID id = offering.getId();

        entityManager.clear();

        OfferingEntity loaded = entityManager.find(
            OfferingEntity.class, id
        );

        assertEquals(
            OfferingStatus.OPEN,
            loaded.getStatus()
        );
    }

    @Test
    void shouldMapMultipleCurrencies() {

        OfferingEntity offering = createOffering();

        offering.updateFinancials(
            currency("USD"),
            new BigDecimal("1000000.25"),
            null
        );

        entityManager.persist(offering);
        entityManager.flush();

        UUID id = offering.getId();

        entityManager.clear();

        OfferingEntity loaded = entityManager.find(
            OfferingEntity.class, id
        );

        assertEquals(
            "USD",
            loaded.getCurrency().getCurrencyCode()
        );
    }

    @Test
    void shouldLoadOfferingTimestamps() {

        OfferingEntity offering = createOffering();

        entityManager.persist(offering);
        entityManager.flush();
        entityManager.refresh(offering);

        assertNotNull(offering.getCreatedAt());
        assertNotNull(offering.getUpdatedAt());
    }

    @Test
    void shouldPersistSecurity() {

        SecurityEntity security = createSecurity();

        security.updateIdentity(
            "Ordinary Equity Shares",
            "Class A",
            null
        );

        entityManager.persist(security);
        entityManager.flush();

        UUID id = security.getId();

        entityManager.clear();

        SecurityEntity loaded = entityManager.find(
            SecurityEntity.class, id
        );

        assertEquals(
            SecurityType.COMMON_STOCK,
            loaded.getSecurityType()
        );

        assertEquals(
            "Class A",
            loaded.getShareClass()
        );
    }

    @Test
    void shouldPreserveFaceValuePrecision() {

        SecurityEntity security = createSecurity();

        BigDecimal faceValue =
            new BigDecimal("10.12345678");

        security.updateFaceValue(
            currency("INR"),
            faceValue
        );

        entityManager.persist(security);
        entityManager.flush();

        UUID id = security.getId();

        entityManager.clear();

        SecurityEntity loaded = entityManager.find(
            SecurityEntity.class, id
        );

        assertEquals(
            0,
            faceValue.compareTo(loaded.getFaceValue())
        );
    }

    @Test
    void shouldSupportUnknownFaceValue() {

        SecurityEntity security = createSecurity();

        entityManager.persist(security);
        entityManager.flush();

        UUID id = security.getId();

        entityManager.clear();

        SecurityEntity loaded = entityManager.find(
            SecurityEntity.class, id
        );

        assertNull(loaded.getFaceValue());
        assertNull(loaded.getCurrency());
    }

    @Test
    void shouldRejectInvalidSecurityIsin() {

        SecurityEntity security = createSecurity();

        assertThrows(
            IllegalArgumentException.class,
            () -> security.updateIdentity(
                "Ordinary Shares",
                null,
                "US0378331006"
            )
        );
    }

    @Test
    void shouldRejectNegativeFaceValue() {

        SecurityEntity security = createSecurity();

        assertThrows(
            IllegalArgumentException.class,
            () -> security.updateFaceValue(
                currency("INR"),
                new BigDecimal("-10")
            )
        );
    }

    @Test
    void shouldPreserveStateAfterFailedValidation() {

        OfferingEntity offering = createOffering();

        offering.updateFinancials(
            currency("INR"),
            new BigDecimal("5000000000"),
            null
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> offering.updateFinancials(
                currency("USD"),
                new BigDecimal("100"),
                new BigDecimal("-1")
            )
        );

        assertEquals(
            "INR",
            offering.getCurrency().getCurrencyCode()
        );

        assertEquals(
            0,
            new BigDecimal("5000000000")
                .compareTo(offering.getEstimatedIssueSize())
        );

        assertNull(offering.getFinalIssueSize());
    }
}
