package com.ipoframe.ipocore.offering.infrastructure.persistence.entity;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.CompanyEntity;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CurrencyEntity;
import com.ipoframe.ipocore.shared.validation.FinancialRules;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "offerings", schema = "core")
public class OfferingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(
        name = "id",
        nullable = false,
        updatable = false
    )
    private UUID id;

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "company_id",
        nullable = false,
        updatable = false
    )
    private CompanyEntity company;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "offering_type",
        length = 30,
        nullable = false
    )
    private OfferingType offeringType;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "status",
        length = 30,
        nullable = false
    )
    private OfferingStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code")
    private CurrencyEntity currency;

    @Column(
        name = "estimated_issue_size",
        precision = 30,
        scale = 8
    )
    private BigDecimal estimatedIssueSize;

    @Column(
        name = "final_issue_size",
        precision = 30,
        scale = 8
    )
    private BigDecimal finalIssueSize;

    @Column(
        name = "description",
        columnDefinition = "text"
    )
    private String description;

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

    protected OfferingEntity() {
    }

    public OfferingEntity(
        CompanyEntity company,
        OfferingType offeringType,
        OfferingStatus status
    ) {

        this.company = Objects.requireNonNull(
            company, "Company is required"
        );

        this.offeringType = Objects.requireNonNull(
            offeringType, "Offering type is required"
        );

        this.status = Objects.requireNonNull(
            status, "Offering status is required"
        );
    }

    public void updateFinancials(
        CurrencyEntity currency,
        BigDecimal estimatedIssueSize,
        BigDecimal finalIssueSize
    ) {

        BigDecimal estimated =
            FinancialRules.optionalNonNegative(
                estimatedIssueSize,
                "Estimated issue size",
                30,
                8
            );

        BigDecimal actual =
            FinancialRules.optionalNonNegative(
                finalIssueSize,
                "Final issue size",
                30,
                8
            );

        FinancialRules.requireCurrency(
            currency,
            estimated,
            actual
        );

        this.currency = currency;
        this.estimatedIssueSize = estimated;
        this.finalIssueSize = actual;
    }

    public void updateStatus(OfferingStatus status) {

        this.status = Objects.requireNonNull(
            status, "Offering status is required"
        );
    }

    public void updateDescription(String description) {
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public CompanyEntity getCompany() {
        return company;
    }

    public OfferingType getOfferingType() {
        return offeringType;
    }

    public OfferingStatus getStatus() {
        return status;
    }

    public CurrencyEntity getCurrency() {
        return currency;
    }

    public BigDecimal getEstimatedIssueSize() {
        return estimatedIssueSize;
    }

    public BigDecimal getFinalIssueSize() {
        return finalIssueSize;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
