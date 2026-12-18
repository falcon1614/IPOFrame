package com.ipoframe.ipocore.reference.infrastructure.persistence.repository;

import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.ExchangeEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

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
class ExchangeRepositoryTest {

    @Autowired
    private ExchangeRepository repository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldFindNseByMic() {

        ExchangeEntity exchange = repository
            .findByMic("XNSE")
            .orElseThrow();

        assertEquals("XNSE", exchange.getMic());
        assertNotNull(exchange.getId());
    }

    @Test
    void shouldReturnEmptyForUnknownMic() {

        assertTrue(
            repository.findByMic("ZZZZ").isEmpty()
        );
    }

    @Test
    void shouldCheckMicExistence() {

        assertTrue(repository.existsByMic("XNSE"));
        assertFalse(repository.existsByMic("ZZZZ"));
    }

    @Test
    void shouldFindIndianExchanges() {

        List<ExchangeEntity> exchanges =
            repository
                .findByCountry_CountryCodeAndActiveTrueOrderByNameAsc(
                    "IN"
                );

        List<String> mics = exchanges.stream()
            .map(ExchangeEntity::getMic)
            .toList();

        assertTrue(mics.contains("XNSE"));
        assertTrue(mics.contains("XBOM"));
    }

    @Test
    void shouldFindInrExchanges() {

        List<ExchangeEntity> exchanges =
            repository
                .findByDefaultCurrency_CurrencyCodeAndActiveTrueOrderByNameAsc(
                    "INR"
                );

        assertTrue(
            exchanges.stream()
                .anyMatch(e -> "XNSE".equals(e.getMic()))
        );
    }

    @Test
    void shouldRetrieveSeededExchanges() {

        assertTrue(repository.count() >= 27);
    }

    @Test
    void shouldFetchDetailedExchangeRelationships() {

        entityManager.clear();

        ExchangeEntity exchange = repository
            .findDetailedByMic("XNSE")
            .orElseThrow();

        assertTrue(
            Hibernate.isInitialized(exchange.getCountry())
        );

        assertTrue(
            Hibernate.isInitialized(exchange.getDefaultCurrency())
        );

        assertEquals(
            "IN",
            exchange.getCountry().getCountryCode()
        );

        assertEquals(
            "INR",
            exchange.getDefaultCurrency().getCurrencyCode()
        );
    }

    @Test
    void shouldFetchRelationshipsUsingEntityGraph() {

        entityManager.clear();

        List<ExchangeEntity> exchanges =
            repository.findAllByActiveTrueOrderByNameAsc();

        assertTrue(exchanges.size() >= 27);

        for (ExchangeEntity exchange : exchanges) {

            assertTrue(
                Hibernate.isInitialized(exchange.getCountry())
            );

            assertTrue(
                Hibernate.isInitialized(
                    exchange.getDefaultCurrency()
                )
            );
        }
    }

    @Test
    void shouldAccessFetchedRelationshipsAfterDetachment() {

        ExchangeEntity exchange = repository
            .findDetailedByMic("XNSE")
            .orElseThrow();

        entityManager.clear();

        assertEquals(
            "India",
            exchange.getCountry().getName()
        );

        assertEquals(
            "INR",
            exchange.getDefaultCurrency().getCurrencyCode()
        );
    }
}
