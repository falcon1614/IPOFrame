package com.ipoframe.ipocore.shared.persistence;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SearchPatternsTest {

    @Test
    void shouldCreateContainsPattern() {

        assertEquals(
            "%Apple%",
            SearchPatterns.contains("Apple")
        );
    }

    @Test
    void shouldTrimWhitespace() {

        assertEquals(
            "%Apple%",
            SearchPatterns.contains("  Apple  ")
        );
    }

    @Test
    void shouldEscapePercent() {

        assertEquals(
            "%100!%%",
            SearchPatterns.contains("100%")
        );
    }

    @Test
    void shouldEscapeUnderscore() {

        assertEquals(
            "%ABC!_Ltd%",
            SearchPatterns.contains("ABC_Ltd")
        );
    }

    @Test
    void shouldEscapeEscapeCharacter() {

        assertEquals(
            "%ABC!!Ltd%",
            SearchPatterns.contains("ABC!Ltd")
        );
    }

    @Test
    void shouldRejectBlankAndNullInput() {

        assertThrows(
            IllegalArgumentException.class,
            () -> SearchPatterns.contains(" ")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> SearchPatterns.contains(null)
        );
    }

    @Test
    void shouldRejectOversizedInput() {

        assertThrows(
            IllegalArgumentException.class,
            () -> SearchPatterns.contains("A".repeat(201))
        );
    }
}
