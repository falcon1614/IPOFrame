package com.ipoframe.ipocore.reference.infrastructure.persistence.repository;

import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.ExchangeEntity;
import com.ipoframe.ipocore.shared.persistence.ReadOnlyRepository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExchangeRepository
        extends ReadOnlyRepository<ExchangeEntity, UUID> {

    Optional<ExchangeEntity> findByMic(String mic);

    boolean existsByMic(String mic);

    List<ExchangeEntity>
        findByCountry_CountryCodeAndActiveTrueOrderByNameAsc(
            String countryCode
        );

    List<ExchangeEntity>
        findByDefaultCurrency_CurrencyCodeAndActiveTrueOrderByNameAsc(
            String currencyCode
        );

    @EntityGraph(
        attributePaths = {"country", "defaultCurrency"}
    )
    List<ExchangeEntity>
        findAllByActiveTrueOrderByNameAsc();

    @Query("""
        SELECT e
        FROM ExchangeEntity e
        JOIN FETCH e.country
        LEFT JOIN FETCH e.defaultCurrency
        WHERE e.mic = :mic
        """)
    Optional<ExchangeEntity> findDetailedByMic(
        @Param("mic") String mic
    );
}
