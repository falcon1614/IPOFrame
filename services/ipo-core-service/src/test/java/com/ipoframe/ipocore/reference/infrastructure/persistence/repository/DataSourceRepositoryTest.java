package com.ipoframe.ipocore.reference.infrastructure.persistence.repository;

import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.DataSourceEntity;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.DataSourceType;

import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@Transactional(readOnly = true)
class DataSourceRepositoryTest {

    @Autowired
    private DataSourceRepository repository;

    @Test
    void shouldFindSecEdgar() {

        DataSourceEntity source = repository
            .findBySourceCode("US_SEC_EDGAR")
            .orElseThrow();

        assertEquals(
            DataSourceType.REGULATOR,
            source.getSourceType()
        );
    }

    @Test
    void shouldFindSebi() {

        DataSourceEntity source = repository
            .findBySourceCode("IN_SEBI")
            .orElseThrow();

        assertEquals(
            "IN",
            source.getCountry().getCountryCode()
        );
    }

    @Test
    void shouldReturnEmptyForUnknownSource() {

        assertTrue(
            repository.findBySourceCode(
                "UNKNOWN_TEST_SOURCE"
            ).isEmpty()
        );
    }

    @Test
    void shouldRetrieveSeededSources() {

        assertTrue(repository.count() >= 32);
    }

    @Test
    void shouldFindActiveRegulators() {

        List<DataSourceEntity> sources =
            repository
                .findBySourceTypeAndActiveTrueOrderBySourceNameAsc(
                    DataSourceType.REGULATOR
                );

        assertTrue(sources.size() >= 5);

        assertTrue(
            sources.stream().allMatch(
                s -> s.getSourceType()
                    == DataSourceType.REGULATOR
            )
        );
    }

    @Test
    void shouldFindIndianSources() {

        List<DataSourceEntity> sources =
            repository
                .findByCountry_CountryCodeAndActiveTrueOrderBySourceNameAsc(
                    "IN"
                );

        assertTrue(
            sources.stream().anyMatch(
                s -> "IN_SEBI".equals(s.getSourceCode())
            )
        );
    }

    @Test
    void shouldFindOfficialIndianSources() {

        List<DataSourceEntity> sources =
            repository.findOfficialSourcesByCountry("IN");

        assertTrue(sources.size() >= 3);

        assertTrue(
            sources.stream().allMatch(
                s -> s.isOfficial() && s.isActive()
            )
        );
    }

    @Test
    void shouldFetchOfficialSourcesWithCountries() {

        List<DataSourceEntity> sources =
            repository
                .findAllByOfficialTrueAndActiveTrueOrderBySourceNameAsc();

        assertTrue(sources.size() >= 32);

        for (DataSourceEntity source : sources) {

            assertTrue(source.isOfficial());
            assertTrue(source.isActive());

            assertTrue(
                Hibernate.isInitialized(source.getCountry())
            );
        }
    }
}
