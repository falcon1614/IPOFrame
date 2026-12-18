package com.ipoframe.ipocore.company.infrastructure.persistence.repository;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CountryEntity;
import com.ipoframe.ipocore.shared.persistence.SearchPatterns;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@Transactional
class CompanyRepositoryTest {

    @Autowired
    private CompanyRepository repository;

    @Autowired
    private CompanyAliasRepository aliasRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private final String token =
        UUID.randomUUID().toString();

    private Pageable pageRequest() {
        return PageRequest.of(
            0,
            20,
            Sort.by("displayName", "id")
        );
    }

    private CompanyEntity createCompany(String suffix) {

        CountryEntity country = entityManager.find(
            CountryEntity.class, "IN"
        );

        CompanyEntity company = new CompanyEntity(
            "IPOFrame Repo Test " + token + " " + suffix,
            "Test " + token + " " + suffix,
            country
        );

        company.updateClassification(
            "Software " + token,
            "Technology " + token
        );

        CompanyEntity saved = repository.save(company);

        entityManager.flush();

        return saved;
    }

    @Test
    void shouldSaveAndFindCompany() {

        CompanyEntity company = createCompany("A");

        UUID id = company.getId();

        entityManager.clear();

        assertTrue(repository.findById(id).isPresent());
    }

    @Test
    void shouldReturnEmptyForUnknownCompany() {

        assertTrue(
            repository.findById(UUID.randomUUID()).isEmpty()
        );
    }

    @Test
    void shouldUpdateExistingCompany() {

        CompanyEntity company = createCompany("A");

        UUID id = company.getId();

        entityManager.clear();

        CompanyEntity detached = company;

        detached.rename(
            detached.getLegalName(),
            "Updated " + token
        );

        CompanyEntity saved = repository.save(detached);

        entityManager.flush();
        entityManager.clear();

        assertEquals(id, saved.getId());

        assertEquals(
            "Updated " + token,
            repository.findById(id)
                .orElseThrow()
                .getDisplayName()
        );
    }

    @Test
    void shouldSaveMultipleCompanies() {

        CountryEntity country = entityManager.find(
            CountryEntity.class, "IN"
        );

        List<CompanyEntity> companies = repository.saveAll(
            List.of(
                new CompanyEntity(
                    "IPOFrame Repo Test " + token + " A",
                    "Test A " + token,
                    country
                ),
                new CompanyEntity(
                    "IPOFrame Repo Test " + token + " B",
                    "Test B " + token,
                    country
                )
            )
        );

        entityManager.flush();

        assertEquals(2, companies.size());

        assertTrue(
            companies.stream()
                .allMatch(c -> c.getId() != null)
        );
    }

    @Test
    void shouldSearchLegalNameIgnoringCase() {

        CompanyEntity company = createCompany("A");

        Page<CompanyEntity> result =
            repository.searchActiveCompanies(
                SearchPatterns.contains(
                    company.getLegalName()
                        .toUpperCase(java.util.Locale.ROOT)
                ),
                pageRequest()
            );

        assertEquals(1, result.getTotalElements());

        assertEquals(
            company.getId(),
            result.getContent().getFirst().getId()
        );
    }

    @Test
    void shouldSearchDisplayName() {

        CompanyEntity company = createCompany("A");

        Page<CompanyEntity> result =
            repository.searchActiveCompanies(
                SearchPatterns.contains(
                    company.getDisplayName()
                ),
                pageRequest()
            );

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void shouldSearchAliasesWithoutDuplicateCompanies() {

        CompanyEntity company = createCompany("A");

        String alias = "Alias " + token;

        aliasRepository.save(
            new CompanyAliasEntity(
                company,
                alias + " One",
                CompanyAliasType.TRADE_NAME,
                "en",
                null,
                null
            )
        );

        aliasRepository.save(
            new CompanyAliasEntity(
                company,
                alias + " Two",
                CompanyAliasType.FORMER_NAME,
                "en",
                null,
                null
            )
        );

        entityManager.flush();

        Page<CompanyEntity> result =
            repository.searchActiveCompanies(
                SearchPatterns.contains(alias),
                pageRequest()
            );

        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());

        assertEquals(
            company.getId(),
            result.getContent().getFirst().getId()
        );
    }

    @Test
    void shouldExcludeInactiveCompaniesFromSearch() {

        CompanyEntity company = createCompany("A");

        company.deactivate();

        entityManager.flush();

        Page<CompanyEntity> result =
            repository.searchActiveCompanies(
                SearchPatterns.contains(token),
                pageRequest()
            );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldPaginateSearchResults() {

        createCompany("A");
        createCompany("B");
        createCompany("C");

        Page<CompanyEntity> result =
            repository.searchActiveCompanies(
                SearchPatterns.contains(token),
                PageRequest.of(
                    0, 2,
                    Sort.by("displayName", "id")
                )
            );

        assertEquals(3, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
        assertEquals(2, result.getNumberOfElements());
        assertTrue(result.hasNext());
    }

    @Test
    void shouldRetrieveActiveCompaniesUsingSlice() {

        createCompany("A");
        createCompany("B");

        Slice<CompanyEntity> result =
            repository
                .findByActiveTrueOrderByDisplayNameAscIdAsc(
                    PageRequest.of(0, 1)
                );

        assertEquals(1, result.getNumberOfElements());
        assertTrue(result.hasNext());
    }

    @Test
    void shouldFindPotentialDuplicateByLegalNameAndCountry() {

        CompanyEntity company = createCompany("A");

        List<CompanyEntity> matches =
            repository
                .findByLegalNameIgnoreCaseAndCountry_CountryCode(
                    company.getLegalName(),
                    "IN"
                );

        assertTrue(
            matches.stream().anyMatch(
                c -> c.getId().equals(company.getId())
            )
        );
    }

    @Test
    void shouldFetchCountryWithCompanyDetails() {

        CompanyEntity company = createCompany("A");

        UUID id = company.getId();

        entityManager.clear();

        CompanyEntity loaded =
            repository.findDetailedById(id).orElseThrow();

        assertTrue(
            Hibernate.isInitialized(loaded.getCountry())
        );

        entityManager.clear();

        assertEquals(
            "IN",
            loaded.getCountry().getCountryCode()
        );
    }
}
