package com.ipoframe.ipocore.security.infrastructure.persistence.entity;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.CompanyEntity;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CurrencyEntity;
import com.ipoframe.ipocore.security.domain.IsinValidator;
import com.ipoframe.ipocore.shared.validation.FinancialRules;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "securities", schema = "core")
public class SecurityEntity {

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
        name = "security_type",
        length = 30,
        nullable = false
    )
    private SecurityType securityType;

    @Column(
        name = "security_name",
        length = 255
    )
    private String securityName;

    @Column(
        name = "share_class",
        length = 100
    )
    private String shareClass;

    @Column(
        name = "isin",
        length = 12,
        unique = true
    )
    private String isin;

    @Column(
        name = "face_value",
        precision = 24,
        scale = 8
    )
    private BigDecimal faceValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code")
    private CurrencyEntity currency;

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

    protected SecurityEntity() {
    }

    public SecurityEntity(
        CompanyEntity company,
        SecurityType securityType
    ) {

        this.company = Objects.requireNonNull(
            company, "Company is required"
        );

        this.securityType = Objects.requireNonNull(
            securityType, "Security type is required"
        );
    }

    public void updateIdentity(
        String securityName,
        String shareClass,
        String isin
    ) {

        String name =
            FinancialRules.optionalText(
                securityName,
                "Security name",
                255
            );

        String classification =
            FinancialRules.optionalText(
                shareClass,
                "Share class",
                100
            );

        String identifier =
            IsinValidator.normalizeOptional(isin);

        this.securityName = name;
        this.shareClass = classification;
        this.isin = identifier;
    }

    public void updateFaceValue(
        CurrencyEntity currency,
        BigDecimal faceValue
    ) {

        BigDecimal normalized =
            FinancialRules.optionalNonNegative(
                faceValue,
                "Face value",
                24,
                8
            );

        FinancialRules.requireCurrency(
            currency,
            normalized
        );

        this.currency = currency;
        this.faceValue = normalized;
    }

    public UUID getId() {
        return id;
    }

    public CompanyEntity getCompany() {
        return company;
    }

    public SecurityType getSecurityType() {
        return securityType;
    }

    public String getSecurityName() {
        return securityName;
    }

    public String getShareClass() {
        return shareClass;
    }

    public String getIsin() {
        return isin;
    }

    public BigDecimal getFaceValue() {
        return faceValue;
    }

    public CurrencyEntity getCurrency() {
        return currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
