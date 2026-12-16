package com.ipoframe.ipocore.reference.api;

import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Profile("dev")
@RestController
@RequestMapping("/api/v1/reference")
public class ReferenceStatusController {

    private final JdbcTemplate jdbcTemplate;

    public ReferenceStatusController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/status")
    public Map<String, Object> getReferenceStatus() {

        return jdbcTemplate.queryForMap("""
            SELECT
                current_database() AS database,
                current_user AS database_user,
                (SELECT COUNT(*) FROM reference.countries)
                    AS countries,
                (SELECT COUNT(*) FROM reference.currencies)
                    AS currencies,
                (SELECT COUNT(*) FROM reference.exchanges)
                    AS exchanges,
                (SELECT COUNT(*) FROM reference.data_sources)
                    AS data_sources
            """);
    }
}
