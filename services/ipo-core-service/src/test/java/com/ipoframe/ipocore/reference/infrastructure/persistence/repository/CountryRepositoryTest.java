package com.ipoframe.ipocore.reference.infrastructure.persistence.repository;

import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CountryEntity;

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
class CountryRepositoryTest {

    @Autowired
    private CountryRepository repository;

    @Test
    void shouldFindIndiaByPrimaryKey() {

        CountryEntity country = repository
            .findById("IN")
            .orElseThrow();

        assertEquals("India", country.getName());
    }

    @Test
    void shouldFindCountryByAlpha3Code() {

        CountryEntity country = repository
            .findByCountryCodeAlpha3("IND")
            .orElseThrow();

        assertEquals("IN", country.getCountryCode());
    }

    @Test
    void shouldReturnEmptyForUnknownCountry() {

        assertTrue(
            repository.findById("ZZ").isEmpty()
        );
    }

    @Test
    void shouldCheckCountryExistence() {

        assertTrue(repository.existsById("IN"));
        assertFalse(repository.existsById("ZZ"));
    }

    @Test
    void shouldRetrieveSeededCountries() {

        assertTrue(repository.count() >= 23);
    }

    @Test
    void shouldFindActiveCountries() {

        List<CountryEntity> countries =
            repository.findAllByActiveTrueOrderByNameAsc();

        assertTrue(countries.size() >= 23);

        assertTrue(
            countries.stream()
                .anyMatch(c -> "IN".equals(c.getCountryCode()))
        );
    }

    @Test
    void shouldSearchCountryNameIgnoringCase() {

        List<CountryEntity> countries =
            repository
                .findByNameContainingIgnoreCaseAndActiveTrueOrderByNameAsc(
                    "iNdIa"
                );

        assertTrue(
            countries.stream()
                .anyMatch(c -> "IN".equals(c.getCountryCode()))
        );
    }

    @Test
    void shouldSearchRegionIgnoringCase() {

        CountryEntity india = repository
            .findById("IN")
            .orElseThrow();

        assertNotNull(india.getRegion());

        List<CountryEntity> countries =
            repository
                .findByRegionIgnoreCaseAndActiveTrueOrderByNameAsc(
                    india.getRegion().toLowerCase(
                        java.util.Locale.ROOT
                    )
                );

        assertTrue(
            countries.stream()
                .anyMatch(c -> "IN".equals(c.getCountryCode()))
        );
    }
}
