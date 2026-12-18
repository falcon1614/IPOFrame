package com.ipoframe.ipocore.company.infrastructure.persistence.repository;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CountryEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@Transactional
class CompanyAliasRepositoryTest {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private CompanyAliasRepository repository;

    @PersistenceContext
    private EntityManager entityManager;

    private CompanyEntity createCompany() {

        return companyRepository.save(
            new CompanyEntity(
                "IPOFrame Repo Test " + UUID.randomUUID(),
                "Alias Test",
                entityManager.find(
                    CountryEntity.class, "IN"
                )
            )
        );
    }

    private CompanyAliasEntity createAlias(
        CompanyEntity company,
        String name,
        CompanyAliasType type,
        LocalDate from,
        LocalDate to
    ) {

        CompanyAliasEntity alias = repository.save(
            new CompanyAliasEntity(
                company, name, type, "en", from, to
            )
        );

        entityManager.flush();

        return alias;
    }

    @Test
    void shouldRetrieveAllCompanyAliases() {

        CompanyEntity company = createCompany();

        createAlias(
            company, "Alias A",
            CompanyAliasType.TRADE_NAME, null, null
        );

        createAlias(
            company, "Alias B",
            CompanyAliasType.FORMER_NAME, null, null
        );

        assertEquals(
            2,
            repository
                .findByCompany_IdOrderByAliasNameAsc(
                    company.getId()
                ).size()
        );
    }

    @Test
    void shouldFilterAliasesByType() {

        CompanyEntity company = createCompany();

        createAlias(
            company, "Former Name",
            CompanyAliasType.FORMER_NAME, null, null
        );

        createAlias(
            company, "Trade Name",
            CompanyAliasType.TRADE_NAME, null, null
        );

        var result = repository
            .findByCompany_IdAndAliasTypeOrderByAliasNameAsc(
                company.getId(),
                CompanyAliasType.FORMER_NAME
            );

        assertEquals(1, result.size());

        assertEquals(
            CompanyAliasType.FORMER_NAME,
            result.getFirst().getAliasType()
        );
    }

    @Test
    void shouldFindAliasIgnoringCase() {

        CompanyEntity company = createCompany();

        String name = "Alias " + UUID.randomUUID();

        createAlias(
            company, name,
            CompanyAliasType.TRADE_NAME, null, null
        );

        var result = repository.findByAliasNameIgnoreCase(
            name.toUpperCase(java.util.Locale.ROOT),
            PageRequest.of(0, 10)
        );

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void shouldFindHistoricallyValidAlias() {

        CompanyEntity company = createCompany();

        createAlias(
            company, "Historical Name",
            CompanyAliasType.FORMER_NAME,
            LocalDate.of(2015, 1, 1),
            LocalDate.of(2020, 12, 31)
        );

        assertEquals(
            1,
            repository.findValidAliases(
                company.getId(),
                LocalDate.of(2018, 6, 15)
            ).size()
        );
    }

    @Test
    void shouldExcludeExpiredAlias() {

        CompanyEntity company = createCompany();

        createAlias(
            company, "Expired Name",
            CompanyAliasType.FORMER_NAME,
            LocalDate.of(2015, 1, 1),
            LocalDate.of(2020, 12, 31)
        );

        assertTrue(
            repository.findValidAliases(
                company.getId(),
                LocalDate.of(2021, 1, 1)
            ).isEmpty()
        );
    }

    @Test
    void shouldIncludeOpenEndedAndBoundaryAliases() {

        CompanyEntity company = createCompany();

        LocalDate date = LocalDate.of(2020, 1, 1);

        createAlias(
            company, "Open Ended",
            CompanyAliasType.TRADE_NAME,
            date, null
        );

        createAlias(
            company, "Ending Today",
            CompanyAliasType.FORMER_NAME,
            null, date
        );

        assertEquals(
            2,
            repository.findValidAliases(
                company.getId(), date
            ).size()
        );
    }
}
