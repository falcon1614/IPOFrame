package com.ipoframe.ipocore.company.infrastructure.persistence.entity;

import com.ipoframe.ipocore.company.domain.CompanyRules;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "company_aliases", schema = "core")
public class CompanyAliasEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "company_id",
        nullable = false
    )
    private CompanyEntity company;

    @Column(
        name = "alias_name",
        length = 500,
        nullable = false
    )
    private String aliasName;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "alias_type",
        length = 30,
        nullable = false
    )
    private CompanyAliasType aliasType;

    @Column(name = "language_tag", length = 35)
    private String languageTag;

    @Column(name = "valid_from")
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    @Column(
        name = "created_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private Instant createdAt;

    protected CompanyAliasEntity() {
    }

    public CompanyAliasEntity(
        CompanyEntity company,
        String aliasName,
        CompanyAliasType aliasType,
        String languageTag,
        LocalDate validFrom,
        LocalDate validTo
    ) {

        this.company = Objects.requireNonNull(
            company, "Company is required"
        );

        this.aliasName =
            CompanyRules.requiredText(
                aliasName, "Alias name", 500
            );

        this.aliasType = Objects.requireNonNull(
            aliasType, "Alias type is required"
        );

        this.languageTag =
            CompanyRules.optionalText(
                languageTag, "Language tag", 35
            );

        updateValidity(validFrom, validTo);
    }

    public void updateValidity(
        LocalDate validFrom,
        LocalDate validTo
    ) {

        if (validFrom != null
                && validTo != null
                && validTo.isBefore(validFrom)) {

            throw new IllegalArgumentException(
                "Alias validTo cannot precede validFrom"
            );
        }

        this.validFrom = validFrom;
        this.validTo = validTo;
    }

    public UUID getId() {
        return id;
    }

    public CompanyEntity getCompany() {
        return company;
    }

    public String getAliasName() {
        return aliasName;
    }

    public CompanyAliasType getAliasType() {
        return aliasType;
    }

    public String getLanguageTag() {
        return languageTag;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
