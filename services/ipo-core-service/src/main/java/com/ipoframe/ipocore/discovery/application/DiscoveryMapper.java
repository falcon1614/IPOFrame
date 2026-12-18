package com.ipoframe.ipocore.discovery.application;

import com.ipoframe.ipocore.discovery.api.dto.DiscoveryDtos.*;
import com.ipoframe.ipocore.company.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.listing.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.listing.domain.ListingCalculations;
import com.ipoframe.ipocore.calendar.infrastructure.persistence.entity.*;

public final class DiscoveryMapper {

    private DiscoveryMapper() {}

    private static String countryCode(CountryEntity e) {
        return e == null ? null : e.getCountryCode();
    }

    private static String currencyCode(CurrencyEntity e) {
        return e == null ? null : e.getCurrencyCode();
    }

    public static Country country(CountryEntity e) {
        return new Country(
            e.getCountryCode(),
            e.getCountryCodeAlpha3(),
            e.getName(),
            e.getRegion()
        );
    }

    public static Currency currency(CurrencyEntity e) {
        return new Currency(
            e.getCurrencyCode(),
            e.getName(),
            e.getSymbol(),
            e.getMinorUnits()
        );
    }

    public static Exchange exchange(ExchangeEntity e) {
        return new Exchange(
            e.getId(),
            e.getMic(),
            e.getName(),
            countryCode(e.getCountry()),
            currencyCode(e.getDefaultCurrency()),
            e.getTimezone(),
            e.getWebsite()
        );
    }

    public static Company company(CompanyEntity e) {
        return new Company(
            e.getId(),
            e.getLegalName(),
            e.getDisplayName(),
            countryCode(e.getCountry()),
            e.getIndustry(),
            e.getSector(),
            e.getWebsite(),
            e.getDescription(),
            e.getIncorporationDate()
        );
    }

    public static Identifier identifier(
        CompanyIdentifierEntity e
    ) {
        return new Identifier(
            e.getIdentifierType(),
            e.getIdentifierNamespace(),
            e.getIdentifierValue()
        );
    }

    public static Alias alias(CompanyAliasEntity e) {
        return new Alias(
            e.getAliasName(),
            e.getAliasType().name(),
            e.getLanguageTag(),
            e.getValidFrom(),
            e.getValidTo()
        );
    }

    public static Ipo ipo(OfferingEntity e) {
        return new Ipo(
            e.getId(),
            e.getCompany().getId(),
            e.getCompany().getDisplayName(),
            countryCode(e.getCompany().getCountry()),
            e.getOfferingType().name(),
            e.getStatus().name(),
            currencyCode(e.getCurrency()),
            e.getEstimatedIssueSize(),
            e.getFinalIssueSize(),
            e.getUpdatedAt()
        );
    }

    public static OfferingTerms terms(
        OfferingSecurityEntity e
    ) {
        return new OfferingTerms(
            e.getId(),
            e.getSecurity().getId(),
            e.getSecurity().getSecurityType().name(),
            e.getSecurity().getSecurityName(),
            e.getSecurity().getIsin(),
            currencyCode(e.getCurrency()),
            e.getPriceMin(),
            e.getPriceMax(),
            e.getFinalOfferPrice(),
            e.getPrimaryQuantity(),
            e.getSecondaryQuantity(),
            e.getLotSize(),
            ListingCalculations.applicationAmount(
                e.getPriceMax(),
                e.getLotSize()
            ).orElse(null)
        );
    }

    public static Listing listing(ListingEntity e) {

        var terms = e.getOfferingSecurity();

        var listingReturn =
            ListingCalculations.listingReturnPercent(
                terms.getFinalOfferPrice(),
                currencyCode(terms.getCurrency()),
                e.getListingPrice(),
                currencyCode(e.getCurrency())
            ).orElse(null);

        return new Listing(
            e.getId(),
            e.getOffering().getId(),
            e.getExchange().getMic(),
            e.getExchange().getName(),
            e.getTicker(),
            e.getListingStatus().name(),
            currencyCode(e.getCurrency()),
            e.getExpectedListingDate(),
            e.getActualListingDate(),
            e.getListingPrice(),
            listingReturn
        );
    }

    public static Event event(OfferingEventEntity e) {

        boolean eligible =
            e.getEventAt() != null
            && (
                e.getEventStatus()
                    == OfferingEventStatus.EXPECTED
                || e.getEventStatus()
                    == OfferingEventStatus.CONFIRMED
            );

        return new Event(
            e.getId(),
            e.getOffering().getId(),
            e.getListing() == null
                ? null : e.getListing().getId(),
            e.getOffering().getCompany().getDisplayName(),
            e.getEventType(),
            e.getEventStatus().name(),
            e.getEventDate(),
            e.getEventAt(),
            e.getEventTimezone(),
            e.getDescription(),
            eligible
        );
    }
}
