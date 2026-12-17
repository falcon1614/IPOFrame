package com.ipoframe.ipocore.reference.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "countries", schema = "reference")
public class CountryEntity {

    @Id
    @Column(
        name = "country_code",
        length = 2,
        nullable = false,
        updatable = false
    )
    private String countryCode;

    @Column(
        name = "country_code_alpha3",
        length = 3,
        nullable = false,
        unique = true
    )
    private String countryCodeAlpha3;

    @Column(
        name = "name",
        length = 150,
        nullable = false
    )
    private String name;

    @Column(name = "region", length = 100)
    private String region;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(
        name = "created_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private Instant createdAt;

    protected CountryEntity() {
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getCountryCodeAlpha3() {
        return countryCodeAlpha3;
    }

    public String getName() {
        return name;
    }

    public String getRegion() {
        return region;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
