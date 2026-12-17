package com.ipoframe.ipocore.offering.infrastructure.persistence.entity;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.CompanyEntity;
import com.ipoframe.ipocore.security.infrastructure.persistence.entity.SecurityEntity;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CurrencyEntity;
import com.ipoframe.ipocore.shared.validation.FinancialRules;
import com.ipoframe.ipocore.shared.validation.QuantityRules;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
    name = "offering_securities",
    schema = "core"
)
public class OfferingSecurityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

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
        name = "company_id",
        nullable = false,
        updatable = false
    )
    private CompanyEntity company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code")
    private CurrencyEntity currency;

    @Column(name = "price_min", precision = 24, scale = 8)
    private BigDecimal priceMin;

    @Column(name = "price_max", precision = 24, scale = 8)
    private BigDecimal priceMax;

    @Column(
        name = "final_offer_price",
        precision = 24,
        scale = 8
    )
    private BigDecimal finalOfferPrice;

    @Column(
        name = "primary_quantity",
        precision = 24,
        scale = 0
    )
    private BigInteger primaryQuantity;

    @Column(
        name = "secondary_quantity",
        precision = 24,
        scale = 0
    )
    private BigInteger secondaryQuantity;

    @Column(name = "lot_size")
    private Long lotSize;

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

    protected OfferingSecurityEntity() {
    }

    public OfferingSecurityEntity(
        OfferingEntity offering,
        SecurityEntity security
    ) {

        Objects.requireNonNull(
            offering, "Offering is required"
        );

        Objects.requireNonNull(
            security, "Security is required"
        );

        UUID offeringCompanyId =
            offering.getCompany().getId();

        UUID securityCompanyId =
            security.getCompany().getId();

        if (offeringCompanyId == null
                || securityCompanyId == null) {

            throw new IllegalArgumentException(
                "Companies must have assigned identities"
            );
        }

        if (!offeringCompanyId.equals(securityCompanyId)) {

            throw new IllegalArgumentException(
                "Offering and security must belong to the same company"
            );
        }

        this.offering = offering;
        this.security = security;
        this.company = offering.getCompany();
    }

    public void updatePricing(
        CurrencyEntity currency,
        BigDecimal priceMin,
        BigDecimal priceMax,
        BigDecimal finalOfferPrice
    ) {

        BigDecimal min =
            FinancialRules.optionalNonNegative(
                priceMin, "Minimum price", 24, 8
            );

        BigDecimal max =
            FinancialRules.optionalNonNegative(
                priceMax, "Maximum price", 24, 8
            );

        BigDecimal actual =
            FinancialRules.optionalNonNegative(
                finalOfferPrice, "Final offer price", 24, 8
            );

        FinancialRules.requireCurrency(
            currency, min, max, actual
        );

        if (min != null && max != null
                && min.compareTo(max) > 0) {

            throw new IllegalArgumentException(
                "Minimum price cannot exceed maximum price"
            );
        }

        this.currency = currency;
        this.priceMin = min;
        this.priceMax = max;
        this.finalOfferPrice = actual;
    }

    public void updateQuantities(
        BigInteger primaryQuantity,
        BigInteger secondaryQuantity,
        Long lotSize
    ) {

        BigInteger primary =
            QuantityRules.optionalQuantity(
                primaryQuantity, "Primary quantity"
            );

        BigInteger secondary =
            QuantityRules.optionalQuantity(
                secondaryQuantity, "Secondary quantity"
            );

        Long lot =
            QuantityRules.optionalLotSize(lotSize);

        this.primaryQuantity = primary;
        this.secondaryQuantity = secondary;
        this.lotSize = lot;
    }

    public UUID getId() {
        return id;
    }

    public OfferingEntity getOffering() {
        return offering;
    }

    public SecurityEntity getSecurity() {
        return security;
    }

    public CompanyEntity getCompany() {
        return company;
    }

    public CurrencyEntity getCurrency() {
        return currency;
    }

    public BigDecimal getPriceMin() {
        return priceMin;
    }

    public BigDecimal getPriceMax() {
        return priceMax;
    }

    public BigDecimal getFinalOfferPrice() {
        return finalOfferPrice;
    }

    public BigInteger getPrimaryQuantity() {
        return primaryQuantity;
    }

    public BigInteger getSecondaryQuantity() {
        return secondaryQuantity;
    }

    public Long getLotSize() {
        return lotSize;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
