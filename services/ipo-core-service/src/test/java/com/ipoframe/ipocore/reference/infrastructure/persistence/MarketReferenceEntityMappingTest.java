package com.ipoframe.ipocore.reference.infrastructure.persistence;

import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@Transactional(readOnly = true)
class MarketReferenceEntityMappingTest {

    @PersistenceContext
    private EntityManager entityManager;

    private ExchangeEntity findExchange(String mic) {

        return entityManager.createQuery(
            """
            SELECT e
            FROM ExchangeEntity e
            WHERE e.mic = :mic
            """,
            ExchangeEntity.class
        )
        .setParameter("mic", mic)
        .getSingleResult();
    }

    private DataSourceEntity findSource(String code) {

        return entityManager.createQuery(
            """
            SELECT s
            FROM DataSourceEntity s
            WHERE s.sourceCode = :code
            """,
            DataSourceEntity.class
        )
        .setParameter("code", code)
        .getSingleResult();
    }

    @Test
    void shouldMapNseExchange() {

        ExchangeEntity exchange = findExchange("XNSE");

        assertNotNull(exchange.getId());
        assertEquals("XNSE", exchange.getMic());
        assertNotNull(exchange.getName());
        assertTrue(exchange.isActive());
        assertNotNull(exchange.getCreatedAt());
        assertNotNull(exchange.getUpdatedAt());
    }

    @Test
    void shouldMapExchangeCountry() {

        ExchangeEntity exchange = findExchange("XNSE");

        assertEquals(
            "IN",
            exchange.getCountry().getCountryCode()
        );

        assertEquals(
            "India",
            exchange.getCountry().getName()
        );
    }

    @Test
    void shouldMapExchangeCurrency() {

        ExchangeEntity exchange = findExchange("XNSE");

        assertNotNull(exchange.getDefaultCurrency());

        assertEquals(
            "INR",
            exchange.getDefaultCurrency().getCurrencyCode()
        );
    }

    @Test
    void shouldMapGlobalExchangeTimezones() {

        ExchangeEntity nse = findExchange("XNSE");
        ExchangeEntity nyse = findExchange("XNYS");

        assertEquals(
            ZoneId.of("Asia/Kolkata"),
            nse.getZoneId()
        );

        assertEquals(
            ZoneId.of("America/New_York"),
            nyse.getZoneId()
        );
    }

    @Test
    void shouldInitializeLazyCountryWhenAccessed() {

        entityManager.clear();

        ExchangeEntity exchange = findExchange("XNSE");

        CountryEntity country = exchange.getCountry();

        assertFalse(Hibernate.isInitialized(country));

        assertEquals("India", country.getName());

        assertTrue(Hibernate.isInitialized(country));
    }

    @Test
    void shouldFetchExchangeRelationshipsUsingJoinFetch() {

        entityManager.clear();

        ExchangeEntity exchange = entityManager.createQuery(
            """
            SELECT e
            FROM ExchangeEntity e
            JOIN FETCH e.country
            LEFT JOIN FETCH e.defaultCurrency
            WHERE e.mic = :mic
            """,
            ExchangeEntity.class
        )
        .setParameter("mic", "XNSE")
        .getSingleResult();

        assertTrue(
            Hibernate.isInitialized(exchange.getCountry())
        );

        assertNotNull(exchange.getDefaultCurrency());

        assertTrue(
            Hibernate.isInitialized(
                exchange.getDefaultCurrency()
            )
        );
    }

    @Test
    void shouldMapExchangeDataSource() {

        DataSourceEntity source =
            findSource("EXCHANGE_XNSE");

        assertNotNull(source.getId());

        assertEquals(
            DataSourceType.EXCHANGE,
            source.getSourceType()
        );

        assertTrue(source.isOfficial());

        assertEquals(
            "IN",
            source.getCountry().getCountryCode()
        );
    }

    @Test
    void shouldMapRegulatoryDataSource() {

        DataSourceEntity source =
            findSource("US_SEC_EDGAR");

        assertEquals(
            DataSourceType.REGULATOR,
            source.getSourceType()
        );

        assertEquals(
            "US",
            source.getCountry().getCountryCode()
        );

        assertTrue(source.isOfficial());
    }

    @Test
    void shouldDeserializeJsonbMetadata() {

        DataSourceEntity source =
            findSource("EXCHANGE_XNSE");

        assertNotNull(source.getMetadata());

        assertEquals(
            "XNSE",
            source.getMetadata().get("exchange_mic")
        );

        assertTrue(
            source.getMetadata()
                  .containsKey("integration_status")
        );
    }

    @Test
    void shouldProtectTopLevelMetadataFromModification() {

        DataSourceEntity source =
            findSource("EXCHANGE_XNSE");

        assertThrows(
            UnsupportedOperationException.class,
            () -> source.getMetadata().put(
                "test_key",
                "test_value"
            )
        );
    }

    @Test
    void shouldQueryAllExchanges() {

        List<ExchangeEntity> exchanges =
            entityManager.createQuery(
                """
                SELECT e
                FROM ExchangeEntity e
                ORDER BY e.mic
                """,
                ExchangeEntity.class
            ).getResultList();

        assertTrue(exchanges.size() >= 27);
    }

    @Test
    void shouldQueryAllDataSources() {

        Long count = entityManager.createQuery(
            """
            SELECT COUNT(s)
            FROM DataSourceEntity s
            """,
            Long.class
        ).getSingleResult();

        assertTrue(count >= 32);
    }
}
