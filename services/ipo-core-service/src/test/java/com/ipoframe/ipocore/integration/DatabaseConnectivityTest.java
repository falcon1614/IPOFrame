package com.ipoframe.ipocore.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
class DatabaseConnectivityTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldConnectToCorrectDatabase() {

        String database = jdbcTemplate.queryForObject(
            "SELECT current_database()",
            String.class
        );

        assertEquals("ipo_core_db", database);
    }

    @Test
    void shouldUseRestrictedApplicationRole() {

        String user = jdbcTemplate.queryForObject(
            "SELECT current_user",
            String.class
        );

        assertEquals("ipo_core_app", user);
    }

    @Test
    void shouldReadReferenceCountries() {

        Long count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM reference.countries",
            Long.class
        );

        assertNotNull(count);
        assertTrue(count >= 23);
    }

    @Test
    void shouldReadReferenceExchanges() {

        Long count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM reference.exchanges",
            Long.class
        );

        assertNotNull(count);
        assertTrue(count >= 27);
    }

    @Test
    void shouldNotHaveSuperuserPrivileges() {

        Boolean superuser = jdbcTemplate.queryForObject(
            """
            SELECT rolsuper
            FROM pg_roles
            WHERE rolname = current_user
            """,
            Boolean.class
        );

        assertEquals(Boolean.FALSE, superuser);
    }
}
