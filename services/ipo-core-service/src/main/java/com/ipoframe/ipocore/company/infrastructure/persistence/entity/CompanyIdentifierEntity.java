package com.ipoframe.ipocore.company.infrastructure.persistence.entity;

import com.ipoframe.ipocore.company.domain.CompanyRules;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "company_identifiers", schema = "core")
public class CompanyIdentifierEntity {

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
        name = "identifier_type",
        length = 50,
        nullable = false
    )
    private String identifierType;

    @Column(
        name = "identifier_namespace",
        length = 100,
        nullable = false
    )
    private String identifierNamespace;

    @Column(
        name = "identifier_value",
        length = 255,
        nullable = false
    )
    private String identifierValue;

    @Column(
        name = "created_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private Instant createdAt;

    protected CompanyIdentifierEntity() {
    }

    public CompanyIdentifierEntity(
        CompanyEntity company,
        String identifierType,
        String identifierNamespace,
        String identifierValue
    ) {

        this.company = Objects.requireNonNull(
            company, "Company is required"
        );

        this.identifierType =
            CompanyRules.requiredText(
                identifierType,
                "Identifier type",
                50
            );

        this.identifierNamespace =
            CompanyRules.requiredText(
                identifierNamespace,
                "Identifier namespace",
                100
            );

        this.identifierValue =
            CompanyRules.requiredText(
                identifierValue,
                "Identifier value",
                255
            );
    }

    public UUID getId() {
        return id;
    }

    public CompanyEntity getCompany() {
        return company;
    }

    public String getIdentifierType() {
        return identifierType;
    }

    public String getIdentifierNamespace() {
        return identifierNamespace;
    }

    public String getIdentifierValue() {
        return identifierValue;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
