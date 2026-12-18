package com.ipoframe.ipocore.ingestion.application;

import com.ipoframe.ipocore.ingestion.api.RegistrationFilingRequest;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.UUID;

@Service
public class RegistrationFilingService {

    private final JdbcTemplate jdbc;

    public RegistrationFilingService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public UUID persist(RegistrationFilingRequest request) {

        URI uri = URI.create(request.sourceUrl());

        String expectedPath =
            "/Archives/edgar/data/"
            + Long.parseLong(request.cik())
            + "/"
            + request.externalRecordId().replace("-", "")
            + "/";

        if (!"https".equals(uri.getScheme())
                || !"www.sec.gov".equals(uri.getHost())
                || uri.getUserInfo() != null
                || uri.getPort() != -1
                || uri.getQuery() != null
                || uri.getFragment() != null
                || uri.getPath() == null
                || !uri.getPath().startsWith(expectedPath)
                || !uri.getPath()
                    .substring(expectedPath.length())
                    .matches("[A-Za-z0-9_.-]+")
                || !uri.normalize().equals(uri)) {

            throw new IllegalArgumentException(
                "Invalid SEC filing URL"
            );
        }

        UUID sourceId = jdbc.queryForObject("""
            SELECT id
            FROM reference.data_sources
            WHERE source_code = 'US_SEC_EDGAR'
              AND is_active = true
            """, UUID.class);

        return jdbc.queryForObject("""
            INSERT INTO core.registration_filings (
                source_id,
                external_record_id,
                company_name,
                issuer_identifier,
                filing_type,
                filing_date,
                source_url,
                source_jurisdiction,
                raw_content_hash
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, 'US', ?)

            ON CONFLICT (
                source_id,
                external_record_id
            )
            DO UPDATE SET
                last_seen_at = NOW()

            RETURNING id
            """,
            UUID.class,
            sourceId,
            request.externalRecordId(),
            request.companyName(),
            request.cik(),
            request.filingType(),
            request.filingDate(),
            request.sourceUrl(),
            request.rawContentHash()
        );
    }
}
