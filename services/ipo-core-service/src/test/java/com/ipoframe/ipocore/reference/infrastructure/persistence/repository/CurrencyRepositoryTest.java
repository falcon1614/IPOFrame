package com.ipoframe.ipocore.reference.infrastructure.persistence.repository;

import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CurrencyEntity;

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
class CurrencyRepositoryTest {

    @Autowired
    private CurrencyRepository repository;

    @Test
    void shouldFindIndianRupee() {

        CurrencyEntity currency = repository
            .findById("INR")
            .orElseThrow();

        assertEquals("INR", currency.getCurrencyCode());
        assertEquals((short) 2, currency.getMinorUnits());
    }

    @Test
    void shouldFindJapaneseYen() {

        CurrencyEntity currency = repository
            .findById("JPY")
            .orElseThrow();

        assertEquals((short) 0, currency.getMinorUnits());
    }

    @Test
    void shouldReturnEmptyForUnknownCurrency() {

        assertTrue(
            repository.findById("ZZZ").isEmpty()
        );
    }

    @Test
    void shouldRetrieveSeededCurrencies() {

        assertTrue(repository.count() >= 22);
    }

    @Test
    void shouldFindZeroMinorUnitCurrencies() {

        List<CurrencyEntity> currencies =
            repository
                .findByMinorUnitsAndActiveTrueOrderByCurrencyCodeAsc(
                    (short) 0
                );

        assertTrue(
            currencies.stream()
                .anyMatch(c -> "JPY".equals(c.getCurrencyCode()))
        );

        assertTrue(
            currencies.stream()
                .allMatch(c -> c.getMinorUnits() == 0)
        );
    }

    @Test
    void shouldSearchCurrencyNameIgnoringCase() {

        List<CurrencyEntity> currencies =
            repository
                .findByNameContainingIgnoreCaseAndActiveTrueOrderByNameAsc(
                    "rUpEe"
                );

        assertTrue(
            currencies.stream()
                .anyMatch(c -> "INR".equals(c.getCurrencyCode()))
        );
    }

    @Test
    void shouldReturnCurrenciesOrderedByCode() {

        List<String> codes = repository
            .findAllByActiveTrueOrderByCurrencyCodeAsc()
            .stream()
            .map(CurrencyEntity::getCurrencyCode)
            .toList();

        assertTrue(codes.size() >= 22);

        assertEquals(
            codes.stream().sorted().toList(),
            codes
        );
    }
}
