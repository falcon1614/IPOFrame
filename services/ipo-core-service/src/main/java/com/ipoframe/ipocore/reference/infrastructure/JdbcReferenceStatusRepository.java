package com.ipoframe.ipocore.reference.infrastructure;

import com.ipoframe.ipocore.reference.application.port.ReferenceStatusRepository;
import com.ipoframe.ipocore.reference.domain.ReferenceStatus;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcReferenceStatusRepository
        implements ReferenceStatusRepository {

    private static final String STATUS_QUERY = """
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
        """;

    private final JdbcTemplate jdbcTemplate;

    public JdbcReferenceStatusRepository(
            JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ReferenceStatus getStatus() {

        return jdbcTemplate.queryForObject(
            STATUS_QUERY,
            (rs, rowNum) -> new ReferenceStatus(
                rs.getString("database"),
                rs.getString("database_user"),
                rs.getLong("countries"),
                rs.getLong("currencies"),
                rs.getLong("exchanges"),
                rs.getLong("data_sources")
            )
        );
    }
}
