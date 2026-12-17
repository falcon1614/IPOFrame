package com.ipoframe.ipocore.company.infrastructure.persistence.entity;

import com.ipoframe.ipocore.company.domain.CompanyRules;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CountryEntity;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "companies", schema = "core")
public class CompanyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(
        name = "legal_name",
        length = 500,
        nullable = false
    )
    private String legalName;

    @Column(
        name = "display_name",
        length = 255,
        nullable = false
    )
    private String displayName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_code")
    private CountryEntity country;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "website", columnDefinition = "text")
    private String website;

    @Column(name = "industry", length = 150)
    private String industry;

    @Column(name = "sector", length = 150)
    private String sector;

    @Column(name = "incorporation_date")
    private LocalDate incorporationDate;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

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

    protected CompanyEntity() {
    }

    public CompanyEntity(
        String legalName,
        String displayName,
        CountryEntity country
    ) {
        rename(legalName, displayName);
        this.country = country;
    }

    public void rename(
        String legalName,
        String displayName
    ) {

        String validatedLegalName =
            CompanyRules.requiredText(
                legalName, "Legal name", 500
            );

        String validatedDisplayName =
            CompanyRules.requiredText(
                displayName, "Display name", 255
            );

        this.legalName = validatedLegalName;
        this.displayName = validatedDisplayName;
    }

    public void updateClassification(
        String industry,
        String sector
    ) {

        String validatedIndustry =
            CompanyRules.optionalText(
                industry, "Industry", 150
            );

        String validatedSector =
            CompanyRules.optionalText(
                sector, "Sector", 150
            );

        this.industry = validatedIndustry;
        this.sector = validatedSector;
    }

    public void updateProfile(
        String description,
        String website
    ) {
        this.description = description;
        this.website = website;
    }

    public void changeCountry(CountryEntity country) {
        this.country = country;
    }

    public void updateIncorporationDate(LocalDate date) {
        this.incorporationDate = date;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public UUID getId() {
        return id;
    }

    public String getLegalName() {
        return legalName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public CountryEntity getCountry() {
        return country;
    }

    public String getDescription() {
        return description;
    }

    public String getWebsite() {
        return website;
    }

    public String getIndustry() {
        return industry;
    }

    public String getSector() {
        return sector;
    }

    public LocalDate getIncorporationDate() {
        return incorporationDate;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
