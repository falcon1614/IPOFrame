package com.ipoframe.ipocore.discovery.api.dto;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.List;
import java.util.UUID;

public final class DiscoveryDtos {

    private DiscoveryDtos() {}

    public record Country(
        String code,
        String alpha3,
        String name,
        String region
    ) {}

    public record Currency(
        String code,
        String name,
        String symbol,
        Short minorUnits
    ) {}

    public record Exchange(
        UUID id,
        String mic,
        String name,
        String countryCode,
        String currencyCode,
        String timezone,
        String website
    ) {}

    public record Company(
        UUID id,
        String legalName,
        String displayName,
        String countryCode,
        String industry,
        String sector,
        String website,
        String description,
        LocalDate incorporationDate
    ) {}

    public record Identifier(
        String type,
        String namespace,
        String value
    ) {}

    public record Alias(
        String name,
        String type,
        String languageTag,
        LocalDate validFrom,
        LocalDate validTo
    ) {}

    public record CompanyDetails(
        Company company,
        List<Identifier> identifiers,
        List<Alias> aliases
    ) {}

    public record Ipo(
        UUID id,
        UUID companyId,
        String companyName,
        String countryCode,
        String offeringType,
        String status,
        String currencyCode,
        BigDecimal estimatedIssueSize,
        BigDecimal finalIssueSize,
        Instant updatedAt
    ) {}

    public record OfferingTerms(
        UUID id,
        UUID securityId,
        String securityType,
        String securityName,
        String isin,
        String currencyCode,
        BigDecimal priceMin,
        BigDecimal priceMax,
        BigDecimal finalOfferPrice,
        BigInteger primaryQuantity,
        BigInteger secondaryQuantity,
        Long lotSize,
        BigDecimal estimatedApplicationAmount
    ) {}

    public record Listing(
        UUID id,
        UUID offeringId,
        String exchangeMic,
        String exchangeName,
        String ticker,
        String status,
        String currencyCode,
        LocalDate expectedListingDate,
        LocalDate actualListingDate,
        BigDecimal listingPrice,
        BigDecimal listingReturnPercent
    ) {}

    public record Event(
        UUID id,
        UUID offeringId,
        UUID listingId,
        String companyName,
        String eventType,
        String status,
        LocalDate eventDate,
        Instant eventAt,
        String timezone,
        String description,
        boolean countdownEligible
    ) {}

    public record IpoDetails(
        Ipo ipo,
        Company company,
        String description,
        List<OfferingTerms> terms,
        List<Listing> listings,
        List<Event> events
    ) {}

    public record Statistics(
        long upcoming,
        long open,
        long closed,
        long completed,
        long listed,
        Instant generatedAt
    ) {}
}
