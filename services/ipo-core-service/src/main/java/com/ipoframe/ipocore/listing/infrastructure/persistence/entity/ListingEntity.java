package com.ipoframe.ipocore.listing.infrastructure.persistence.entity;

import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.OfferingEntity;
import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.OfferingSecurityEntity;
import com.ipoframe.ipocore.security.infrastructure.persistence.entity.SecurityEntity;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.ExchangeEntity;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CurrencyEntity;
import com.ipoframe.ipocore.shared.validation.FinancialRules;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "listings", schema = "core")
public class ListingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "offering_security_id",
        nullable = false,
        updatable = false
    )
    private OfferingSecurityEntity offeringSecurity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "offering_id",
        nullable = false,
        updatable = false
    )
    private OfferingEntity offering;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "security_id",
        nullable = false,
        updatable = false
    )
    private SecurityEntity security;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "exchange_id",
        nullable = false,
        updatable = false
    )
    private ExchangeEntity exchange;

    @Column(name = "ticker", length = 50)
    private String ticker;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code")
    private CurrencyEntity currency;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "listing_status",
        length = 30,
        nullable = false
    )
    private ListingStatus listingStatus;

    @Column(name = "expected_listing_date")
    private LocalDate expectedListingDate;

    @Column(name = "actual_listing_date")
    private LocalDate actualListingDate;

    @Column(
        name = "listing_price",
        precision = 24,
        scale = 8
    )
    private BigDecimal listingPrice;

    @Column(
        name = "created_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private Instant createdAt;

    @Column(
        name = "updated_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private Instant updatedAt;

    protected ListingEntity() {
    }

    public ListingEntity(
        OfferingSecurityEntity offeringSecurity,
        ExchangeEntity exchange
    ) {

        this.offeringSecurity = Objects.requireNonNull(
            offeringSecurity,
            "Offering security is required"
        );

        this.exchange = Objects.requireNonNull(
            exchange,
            "Exchange is required"
        );

        this.offering = offeringSecurity.getOffering();
        this.security = offeringSecurity.getSecurity();
        this.listingStatus = ListingStatus.EXPECTED;
    }

    public void updateTicker(String ticker) {

        this.ticker = FinancialRules.optionalText(
            ticker, "Ticker", 50
        );
    }

    public void updateSchedule(
        LocalDate expectedListingDate,
        LocalDate actualListingDate
    ) {

        this.expectedListingDate = expectedListingDate;
        this.actualListingDate = actualListingDate;
    }

    public void updateStatus(ListingStatus status) {

        this.listingStatus = Objects.requireNonNull(
            status, "Listing status is required"
        );
    }

    public void updateListingPrice(
        CurrencyEntity currency,
        BigDecimal listingPrice
    ) {

        BigDecimal normalized =
            FinancialRules.optionalNonNegative(
                listingPrice, "Listing price", 24, 8
            );

        FinancialRules.requireCurrency(
            currency, normalized
        );

        this.currency = currency;
        this.listingPrice = normalized;
    }

    public UUID getId() {
        return id;
    }

    public OfferingSecurityEntity getOfferingSecurity() {
        return offeringSecurity;
    }

    public OfferingEntity getOffering() {
        return offering;
    }

    public SecurityEntity getSecurity() {
        return security;
    }

    public ExchangeEntity getExchange() {
        return exchange;
    }

    public String getTicker() {
        return ticker;
    }

    public CurrencyEntity getCurrency() {
        return currency;
    }

    public ListingStatus getListingStatus() {
        return listingStatus;
    }

    public LocalDate getExpectedListingDate() {
        return expectedListingDate;
    }

    public LocalDate getActualListingDate() {
        return actualListingDate;
    }

    public BigDecimal getListingPrice() {
        return listingPrice;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
