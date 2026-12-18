package com.ipoframe.ipocore.offering.infrastructure.persistence.repository;

import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.OfferingSecurityEntity;
import com.ipoframe.ipocore.shared.persistence.WriteRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OfferingSecurityRepository
        extends WriteRepository<OfferingSecurityEntity, UUID> {

    @EntityGraph(attributePaths = {
        "security", "currency"
    })
    List<OfferingSecurityEntity>
        findByOffering_IdOrderByIdAsc(UUID offeringId);

    Page<OfferingSecurityEntity> findBySecurity_Id(
        UUID securityId,
        Pageable pageable
    );

    Optional<OfferingSecurityEntity>
        findByOffering_IdAndSecurity_Id(
            UUID offeringId,
            UUID securityId
        );

    @EntityGraph(attributePaths = {
        "offering", "security", "company", "currency"
    })
    @Query("""
        SELECT os
        FROM OfferingSecurityEntity os
        WHERE os.id = :id
        """)
    Optional<OfferingSecurityEntity> findDetailedById(
        @Param("id") UUID id
    );

    @Query("""
        SELECT os
        FROM OfferingSecurityEntity os
        WHERE os.currency.currencyCode = :currency
          AND os.priceMin <= :maximum
          AND os.priceMax >= :minimum
        """)
    Page<OfferingSecurityEntity> findOverlappingPriceBands(
        @Param("currency") String currency,
        @Param("minimum") BigDecimal minimum,
        @Param("maximum") BigDecimal maximum,
        Pageable pageable
    );

    Page<OfferingSecurityEntity>
        findByPrimaryQuantityGreaterThanEqual(
            BigInteger minimumQuantity,
            Pageable pageable
        );

    @Query("""
        SELECT os
        FROM OfferingSecurityEntity os
        WHERE os.currency.currencyCode = :currency
          AND os.priceMax * os.lotSize <= :budget
        """)
    Page<OfferingSecurityEntity> findWithinApplicationBudget(
        @Param("currency") String currency,
        @Param("budget") BigDecimal budget,
        Pageable pageable
    );
}
