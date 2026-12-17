package com.ipoframe.ipocore.reference.infrastructure.persistence.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Immutable
@Table(name = "data_sources", schema = "reference")
public class DataSourceEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(
        name = "source_code",
        length = 100,
        nullable = false,
        unique = true
    )
    private String sourceCode;

    @Column(
        name = "source_name",
        length = 255,
        nullable = false
    )
    private String sourceName;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "source_type",
        length = 40,
        nullable = false
    )
    private DataSourceType sourceType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "country_code",
        referencedColumnName = "country_code"
    )
    private CountryEntity country;

    @Column(
        name = "website_url",
        columnDefinition = "text"
    )
    private String websiteUrl;

    @Column(name = "is_official", nullable = false)
    private boolean official;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(
        name = "license_reference",
        columnDefinition = "text"
    )
    private String licenseReference;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
        name = "metadata",
        columnDefinition = "jsonb",
        nullable = false
    )
    private Map<String, Object> metadata;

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

    protected DataSourceEntity() {
    }

    public UUID getId() {
        return id;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public String getSourceName() {
        return sourceName;
    }

    public DataSourceType getSourceType() {
        return sourceType;
    }

    public CountryEntity getCountry() {
        return country;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public boolean isOfficial() {
        return official;
    }

    public boolean isActive() {
        return active;
    }

    public String getLicenseReference() {
        return licenseReference;
    }

    public Map<String, Object> getMetadata() {
        return Collections.unmodifiableMap(
            new LinkedHashMap<>(metadata)
        );
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
