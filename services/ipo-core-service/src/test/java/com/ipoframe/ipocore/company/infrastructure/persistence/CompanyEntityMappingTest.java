package com.ipoframe.ipocore.company.infrastructure.persistence;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CountryEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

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
class CompanyEntityMappingTest {

    @PersistenceContext
    private EntityManager entityManager;

    private CompanyEntity newCompany() {

        CountryEntity country = entityManager.find(
            CountryEntity.class, "IN"
        );

        assertNotNull(country);

        return new CompanyEntity(
            "IPOFrame Test Company " + UUID.randomUUID(),
            "IPOFrame Test",
            country
        );
    }

    private CompanyEntity persistCompany() {

        CompanyEntity company = newCompany();

        entityManager.persist(company);
        entityManager.flush();
        entityManager.refresh(company);

        return company;
    }

    @Test
    void shouldPersistCompanyWithGeneratedUuid() {

        CompanyEntity company = newCompany();

        assertNull(company.getId());

        entityManager.persist(company);
        entityManager.flush();

        assertNotNull(company.getId());

        UUID id = company.getId();

        entityManager.clear();

        CompanyEntity loaded = entityManager.find(
            CompanyEntity.class, id
        );

        assertNotNull(loaded);
        assertEquals(id, loaded.getId());
        assertEquals("IPOFrame Test", loaded.getDisplayName());
        assertTrue(loaded.isActive());
    }

    @Test
    void shouldMapCompanyCountry() {

        CompanyEntity company = persistCompany();

        assertEquals(
            "IN",
            company.getCountry().getCountryCode()
        );
    }

    @Test
    void shouldSupportUnknownCountry() {

        CompanyEntity company = new CompanyEntity(
            "Unknown Country Test " + UUID.randomUUID(),
            "Unknown Country Test",
            null
        );

        entityManager.persist(company);
        entityManager.flush();

        UUID id = company.getId();

        entityManager.clear();

        CompanyEntity loaded = entityManager.find(
            CompanyEntity.class, id
        );

        assertNull(loaded.getCountry());
    }

    @Test
    void shouldRejectBlankLegalName() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new CompanyEntity(
                "   ",
                "Test Company",
                null
            )
        );
    }

    @Test
    void shouldRejectOversizedDisplayName() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new CompanyEntity(
                "Test Company",
                "X".repeat(256),
                null
            )
        );
    }

    @Test
    void shouldLoadDatabaseGeneratedTimestamps() {

        CompanyEntity company = persistCompany();

        assertNotNull(company.getCreatedAt());
        assertNotNull(company.getUpdatedAt());
    }

    @Test
    void shouldUpdateCompanyUsingDirtyChecking() {

        CompanyEntity company = persistCompany();

        Instant createdAt = company.getCreatedAt();
        Instant oldUpdatedAt = company.getUpdatedAt();

        company.updateClassification(
            "Software",
            "Technology"
        );

        entityManager.flush();
        entityManager.refresh(company);

        assertEquals(
            createdAt,
            company.getCreatedAt()
        );

        assertFalse(
            company.getUpdatedAt().isBefore(oldUpdatedAt)
        );

        UUID id = company.getId();

        entityManager.clear();

        CompanyEntity loaded = entityManager.find(
            CompanyEntity.class, id
        );

        assertEquals("Software", loaded.getIndustry());
        assertEquals("Technology", loaded.getSector());
    }

    @Test
    void shouldDeactivateCompany() {

        CompanyEntity company = persistCompany();

        company.deactivate();

        entityManager.flush();

        UUID id = company.getId();

        entityManager.clear();

        CompanyEntity loaded = entityManager.find(
            CompanyEntity.class, id
        );

        assertFalse(loaded.isActive());
    }

    @Test
    void shouldMapIncorporationDate() {

        CompanyEntity company = newCompany();

        LocalDate date = LocalDate.of(2015, 6, 15);

        company.updateIncorporationDate(date);

        entityManager.persist(company);
        entityManager.flush();

        UUID id = company.getId();

        entityManager.clear();

        CompanyEntity loaded = entityManager.find(
            CompanyEntity.class, id
        );

        assertEquals(
            date,
            loaded.getIncorporationDate()
        );
    }

    @Test
    void shouldPersistCompanyIdentifier() {

        CompanyEntity company = persistCompany();

        String value = UUID.randomUUID().toString();

        CompanyIdentifierEntity identifier =
            new CompanyIdentifierEntity(
                company,
                "TEST",
                "IPOFRAME_TEST",
                value
            );

        entityManager.persist(identifier);
        entityManager.flush();

        UUID id = identifier.getId();
        UUID companyId = company.getId();

        entityManager.clear();

        CompanyIdentifierEntity loaded =
            entityManager.find(
                CompanyIdentifierEntity.class, id
            );

        assertEquals(value, loaded.getIdentifierValue());

        assertEquals(
            companyId,
            loaded.getCompany().getId()
        );
    }

    @Test
    void shouldRejectDuplicateCompanyIdentifier() {

        CompanyEntity company = persistCompany();

        String value = UUID.randomUUID().toString();

        CompanyIdentifierEntity first =
            new CompanyIdentifierEntity(
                company,
                "TEST",
                "IPOFRAME_TEST",
                value
            );

        entityManager.persist(first);
        entityManager.flush();

        CompanyIdentifierEntity duplicate =
            new CompanyIdentifierEntity(
                company,
                "TEST",
                "IPOFRAME_TEST",
                value
            );

        PersistenceException error = assertThrows(
            PersistenceException.class,
            () -> {
                entityManager.persist(duplicate);
                entityManager.flush();
            }
        );

        Throwable cause = error;
        boolean uniqueViolation = false;

        while (cause != null) {

            if (cause instanceof SQLException sql
                    && "23505".equals(sql.getSQLState())) {

                uniqueViolation = true;
                break;
            }

            cause = cause.getCause();
        }

        assertTrue(
            uniqueViolation,
            "Expected PostgreSQL unique constraint violation"
        );
    }

    @Test
    void shouldPersistCompanyAliasAndValidateDates() {

        CompanyEntity company = persistCompany();

        LocalDate from = LocalDate.of(2015, 1, 1);
        LocalDate to = LocalDate.of(2023, 12, 31);

        CompanyAliasEntity alias =
            new CompanyAliasEntity(
                company,
                "IPOFrame Former Test Name",
                CompanyAliasType.FORMER_NAME,
                "en",
                from,
                to
            );

        entityManager.persist(alias);
        entityManager.flush();

        UUID id = alias.getId();

        entityManager.clear();

        CompanyAliasEntity loaded =
            entityManager.find(
                CompanyAliasEntity.class, id
            );

        assertEquals(
            CompanyAliasType.FORMER_NAME,
            loaded.getAliasType()
        );

        assertEquals(from, loaded.getValidFrom());
        assertEquals(to, loaded.getValidTo());

        assertThrows(
            IllegalArgumentException.class,
            () -> loaded.updateValidity(to, from)
        );
    }
}
