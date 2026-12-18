package com.ipoframe.ipocore.listing.infrastructure.persistence.repository;

import com.ipoframe.ipocore.listing.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.shared.persistence.WriteRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ListingRepository
        extends WriteRepository<ListingEntity, UUID> {

    @EntityGraph(attributePaths = {
        "exchange", "security", "currency"
    })
    List<ListingEntity>
        findByOffering_IdOrderByIdAsc(UUID offeringId);

    Page<ListingEntity> findByListingStatus(
        ListingStatus listingStatus,
        Pageable pageable
    );

    Page<ListingEntity>
        findByExchange_MicAndListingStatus(
            String mic,
            ListingStatus listingStatus,
            Pageable pageable
        );

    List<ListingEntity>
        findByExchange_MicAndTickerIgnoreCase(
            String mic,
            String ticker
        );

    Optional<ListingEntity>
        findByOfferingSecurity_IdAndExchange_Id(
            UUID offeringSecurityId,
            UUID exchangeId
        );

    @EntityGraph(attributePaths = {
        "exchange", "offering", "security", "currency"
    })
    Page<ListingEntity>
        findByExpectedListingDateBetweenAndListingStatus(
            LocalDate from,
            LocalDate to,
            ListingStatus listingStatus,
            Pageable pageable
        );

    Page<ListingEntity>
        findByActualListingDateBetween(
            LocalDate from,
            LocalDate to,
            Pageable pageable
        );

    @EntityGraph(attributePaths = {
        "exchange", "offering", "offeringSecurity",
        "security", "currency"
    })
    @Query("""
        SELECT l
        FROM ListingEntity l
        WHERE l.id = :id
        """)
    Optional<ListingEntity> findDetailedById(
        @Param("id") UUID id
    );

    long countByListingStatus(ListingStatus listingStatus);
}
