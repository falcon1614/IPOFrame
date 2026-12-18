package com.ipoframe.ipocore.ingestion.api;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/registration-filings")
public class RegistrationDiscoveryController {

    private final JdbcTemplate jdbc;

    public RegistrationDiscoveryController(
        JdbcTemplate jdbc
    ) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public List<Map<String, Object>> discover(
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "0") int page
    ) {

        if (size < 1 || size > 100
                || page < 0 || page > 10000) {

            throw new IllegalArgumentException(
                "Invalid pagination parameters"
            );
        }

        return jdbc.queryForList("""
            SELECT
                id,
                company_name,
                issuer_identifier,
                filing_type,
                filing_date,
                source_url,
                source_jurisdiction,
                review_status
            FROM core.registration_filings
            ORDER BY filing_date DESC, id ASC
            LIMIT ? OFFSET ?
            """,
            size,
            (long) page * size
        );
    }
}
