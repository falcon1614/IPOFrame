package com.ipoframe.ipocore.security.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IsinValidatorTest {

    @Test
    void shouldAcceptValidIsin() {

        assertTrue(
            IsinValidator.isValid("US0378331005")
        );
    }

    @Test
    void shouldRejectInvalidChecksum() {

        assertFalse(
            IsinValidator.isValid("US0378331006")
        );
    }

    @Test
    void shouldRejectInvalidFormat() {

        assertFalse(
            IsinValidator.isValid("ABC123")
        );
    }

    @Test
    void shouldNormalizeLowercaseIsin() {

        assertEquals(
            "US0378331005",
            IsinValidator.normalizeOptional(
                " us0378331005 "
            )
        );
    }

    @Test
    void shouldSupportUnknownIsin() {

        assertNull(
            IsinValidator.normalizeOptional(null)
        );
    }

    @Test
    void shouldRejectInvalidIsinDuringNormalization() {

        assertThrows(
            IllegalArgumentException.class,
            () -> IsinValidator.normalizeOptional(
                "US0378331006"
            )
        );
    }
}
