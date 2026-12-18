package com.ipoframe.ipocore.offering.infrastructure.persistence.repository;

import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.shared.persistence.WriteRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface OfferingRepository
        extends WriteRepository<OfferingEntity, UUID> {

    @EntityGraph(attributePaths = {
        "company", "company.country", "currency"
    })
    Page<OfferingEntity> findByStatus(
        OfferingStatus status,
        Pageable pageable
    );

    @EntityGraph(attributePaths = {
        "company", "currency"
    })
    Page<OfferingEntity> findByStatusIn(
        Collection<OfferingStatus> statuses,
        Pageable pageable
    );

    Page<OfferingEntity> findByCompany_Id(
        UUID companyId,
        Pageable pageable
    );

    Page<OfferingEntity> findByOfferingTypeAndStatus(
        OfferingType offeringType,
        OfferingStatus status,
        Pageable pageable
    );

    @EntityGraph(attributePaths = {
        "company", "company.country", "currency"
    })
    Page<OfferingEntity>
        findByCompany_Country_CountryCodeAndStatus(
            String countryCode,
            OfferingStatus status,
            Pageable pageable
        );

    @EntityGraph(attributePaths = {
        "company", "company.country", "currency"
    })
    @Query("""
        SELECT o
        FROM OfferingEntity o
        WHERE o.id = :id
        """)
    Optional<OfferingEntity> findDetailedById(
        @Param("id") UUID id
    );

    @Query("""
        SELECT o
        FROM OfferingEntity o
        WHERE o.currency.currencyCode = :currency
          AND o.finalIssueSize >= :minimum
          AND o.finalIssueSize <= :maximum
        """)
    Page<OfferingEntity> findByIssueSizeRange(
        @Param("currency") String currency,
        @Param("minimum") BigDecimal minimum,
        @Param("maximum") BigDecimal maximum,
        Pageable pageable
    );

    @Query("""
        SELECT SUM(o.finalIssueSize)
        FROM OfferingEntity o
        WHERE o.currency.currencyCode = :currency
          AND o.status = :status
        """)
    BigDecimal sumFinalIssueSize(
        @Param("currency") String currency,
        @Param("status") OfferingStatus status
    );

    long countByStatus(OfferingStatus status);

    @EntityGraph(attributePaths = {
        "company", "company.country", "currency"
    })
    @Query(
        value = """
            SELECT o FROM OfferingEntity o
            LEFT JOIN o.company.country c
            WHERE o.offeringType = :type
              AND o.company.active = true
              AND (:status IS NULL OR o.status = :status)
              AND (:country IS NULL OR c.countryCode = :country)
              AND (
                  :mic IS NULL OR EXISTS (
                      SELECT l.id FROM ListingEntity l
                      WHERE l.offering = o
                        AND l.exchange.mic = :mic
                  )
              )
            """,
        countQuery = """
            SELECT COUNT(o) FROM OfferingEntity o
            LEFT JOIN o.company.country c
            WHERE o.offeringType = :type
              AND o.company.active = true
              AND (:status IS NULL OR o.status = :status)
              AND (:country IS NULL OR c.countryCode = :country)
              AND (
                  :mic IS NULL OR EXISTS (
                      SELECT l.id FROM ListingEntity l
                      WHERE l.offering = o
                        AND l.exchange.mic = :mic
                  )
              )
            """
    )
    Page<OfferingEntity> discoverIpos(
        @Param("type") OfferingType type,
        @Param("status") OfferingStatus status,
        @Param("country") String country,
        @Param("mic") String mic,
        Pageable pageable
    );

    long countByOfferingTypeAndStatus(
        OfferingType offeringType,
        OfferingStatus status
    );
}
