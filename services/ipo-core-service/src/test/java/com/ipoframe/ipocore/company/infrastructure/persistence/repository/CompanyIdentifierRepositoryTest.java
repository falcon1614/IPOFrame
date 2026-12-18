package com.ipoframe.ipocore.company.infrastructure.persistence.repository;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CountryEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@Transactional
class CompanyIdentifierRepositoryTest {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private CompanyIdentifierRepository repository;

    @PersistenceContext
    private EntityManager entityManager;

    private final String value =
        "000" + UUID.randomUUID();

    private CompanyEntity createCompany() {

        return companyRepository.save(
            new CompanyEntity(
                "IPOFrame Repo Test " + UUID.randomUUID(),
                "Identifier Test",
                entityManager.find(
                    CountryEntity.class, "IN"
                )
            )
        );
    }

    private CompanyIdentifierEntity createIdentifier(
        CompanyEntity company,
        String namespace
    ) {

        CompanyIdentifierEntity identifier =
            repository.save(
                new CompanyIdentifierEntity(
                    company,
                    "TEST",
                    namespace,
                    value
                )
            );

        entityManager.flush();

        return identifier;
    }

    @Test
    void shouldFindExactIdentifierTuple() {

        createIdentifier(
            createCompany(), "IPOFRAME_TEST"
        );

        var result = repository
            .findByIdentifierTypeAndIdentifierNamespaceAndIdentifierValue(
                "TEST", "IPOFRAME_TEST", value
            )
            .orElseThrow();

        assertEquals(value, result.getIdentifierValue());
    }

    @Test
    void shouldCheckIdentifierExistence() {

        createIdentifier(
            createCompany(), "IPOFRAME_TEST"
        );

        assertTrue(
            repository
                .existsByIdentifierTypeAndIdentifierNamespaceAndIdentifierValue(
                    "TEST", "IPOFRAME_TEST", value
                )
        );
    }

    @Test
    void shouldResolveCanonicalCompany() {

        CompanyEntity company = createCompany();

        createIdentifier(company, "IPOFRAME_TEST");

        UUID id = company.getId();

        entityManager.clear();

        CompanyEntity resolved =
            repository.resolveCompany(
                "TEST", "IPOFRAME_TEST", value
            ).orElseThrow();

        assertEquals(id, resolved.getId());
    }

    @Test
    void shouldReturnEmptyForUnknownIdentifier() {

        assertTrue(
            repository.resolveCompany(
                "TEST", "IPOFRAME_TEST", value
            ).isEmpty()
        );
    }

    @Test
    void shouldDistinguishIdentifierNamespaces() {

        CompanyEntity first = createCompany();
        CompanyEntity second = createCompany();

        createIdentifier(first, "IPOFRAME_TEST_A");
        createIdentifier(second, "IPOFRAME_TEST_B");

        assertEquals(
            first.getId(),
            repository.resolveCompany(
                "TEST", "IPOFRAME_TEST_A", value
            ).orElseThrow().getId()
        );

        assertEquals(
            second.getId(),
            repository.resolveCompany(
                "TEST", "IPOFRAME_TEST_B", value
            ).orElseThrow().getId()
        );
    }

    @Test
    void shouldRetrieveCompanyIdentifiers() {

        CompanyEntity company = createCompany();

        createIdentifier(company, "IPOFRAME_TEST_A");
        createIdentifier(company, "IPOFRAME_TEST_B");

        var identifiers = repository
            .findByCompany_IdOrderByIdentifierTypeAscIdentifierNamespaceAscIdentifierValueAsc(
                company.getId()
            );

        assertEquals(2, identifiers.size());
    }
}
