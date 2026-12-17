package com.ipoframe.ipocore.reference.infrastructure.persistence;

import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CountryEntity;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CurrencyEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@Transactional(readOnly = true)
class ReferenceEntityMappingTest {

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldMapIndiaCountry() {

        CountryEntity country =
            entityManager.find(
                CountryEntity.class,
                "IN"
            );

        assertNotNull(country);
        assertEquals("IN", country.getCountryCode());
        assertEquals("IND", country.getCountryCodeAlpha3());
        assertEquals("India", country.getName());
        assertTrue(country.isActive());
        assertNotNull(country.getCreatedAt());
    }

    @Test
    void shouldMapIndianRupeeCurrency() {

        CurrencyEntity currency =
            entityManager.find(
                CurrencyEntity.class,
                "INR"
            );

        assertNotNull(currency);
        assertEquals("INR", currency.getCurrencyCode());
        assertEquals(Short.valueOf((short) 2),
                     currency.getMinorUnits());
        assertTrue(currency.isActive());
        assertNotNull(currency.getCreatedAt());
    }

    @Test
    void shouldMapJapaneseYenMinorUnits() {

        CurrencyEntity currency =
            entityManager.find(
                CurrencyEntity.class,
                "JPY"
            );

        assertNotNull(currency);
        assertEquals(Short.valueOf((short) 0),
                     currency.getMinorUnits());
    }

    @Test
    void shouldReturnNullForUnknownCountry() {

        CountryEntity country =
            entityManager.find(
                CountryEntity.class,
                "ZZ"
            );

        assertNull(country);
    }

    @Test
    void shouldMaintainEntityIdentity() {

        CountryEntity first =
            entityManager.find(
                CountryEntity.class,
                "IN"
            );

        CountryEntity second =
            entityManager.find(
                CountryEntity.class,
                "IN"
            );

        assertNotNull(first);
        assertSame(first, second);
        assertTrue(entityManager.contains(first));
    }

    @Test
    void shouldQueryCountriesUsingJpql() {

        Long count = entityManager.createQuery(
            "SELECT COUNT(c) FROM CountryEntity c",
            Long.class
        ).getSingleResult();

        assertTrue(count >= 23);
    }

    @Test
    void shouldQueryCurrenciesUsingJpql() {

        Long count = entityManager.createQuery(
            "SELECT COUNT(c) FROM CurrencyEntity c",
            Long.class
        ).getSingleResult();

        assertTrue(count >= 22);
    }
}
