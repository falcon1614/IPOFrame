package com.ipoframe.ipocore.reference.infrastructure.persistence.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

@Entity
@Immutable
@Table(name = "exchanges", schema = "reference")
public class ExchangeEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(
        name = "mic",
        length = 4,
        nullable = false,
        unique = true
    )
    private String mic;

    @Column(name = "name", length = 255, nullable = false)
    private String name;

    @Column(name = "short_name", length = 50)
    private String shortName;

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "country_code",
        referencedColumnName = "country_code",
        nullable = false
    )
    private CountryEntity country;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "default_currency_code",
        referencedColumnName = "currency_code"
    )
    private CurrencyEntity defaultCurrency;

    @Column(
        name = "timezone",
        length = 100,
        nullable = false
    )
    private String timezone;

    @Column(name = "website", columnDefinition = "text")
    private String website;

    @Column(name = "is_active", nullable = false)
    private boolean active;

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

    protected ExchangeEntity() {
    }

    public UUID getId() {
        return id;
    }

    public String getMic() {
        return mic;
    }

    public String getName() {
        return name;
    }

    public String getShortName() {
        return shortName;
    }

    public CountryEntity getCountry() {
        return country;
    }

    public CurrencyEntity getDefaultCurrency() {
        return defaultCurrency;
    }

    public String getTimezone() {
        return timezone;
    }

    public ZoneId getZoneId() {
        return ZoneId.of(timezone);
    }

    public String getWebsite() {
        return website;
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
