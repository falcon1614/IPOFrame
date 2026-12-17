package com.ipoframe.ipocore.reference.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Immutable
@Table(name = "currencies", schema = "reference")
public class CurrencyEntity {

    @Id
    @Column(
        name = "currency_code",
        length = 3,
        nullable = false,
        updatable = false
    )
    private String currencyCode;

    @Column(
        name = "name",
        length = 100,
        nullable = false
    )
    private String name;

    @Column(name = "symbol", length = 20)
    private String symbol;

    @Column(name = "minor_units")
    private Short minorUnits;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(
        name = "created_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private Instant createdAt;

    protected CurrencyEntity() {
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public String getName() {
        return name;
    }

    public String getSymbol() {
        return symbol;
    }

    public Short getMinorUnits() {
        return minorUnits;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
