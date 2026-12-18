package com.ipoframe.ipocore.shared.web;

import org.springframework.data.domain.*;
import java.util.Locale;

public final class ApiParameters {

    private ApiParameters() {}

    public static Pageable page(
        int page, int size, Sort sort
    ) {
        if (page < 0 || page > 10000) {
            throw new IllegalArgumentException(
                "Page must be between 0 and 10000"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                "Size must be between 1 and 100"
            );
        }

        return PageRequest.of(page, size, sort);
    }

    public static String country(String value) {
        if (value == null) {
            return null;
        }

        String code = value.strip()
            .toUpperCase(Locale.ROOT);

        if (!code.matches("[A-Z]{2}")) {
            throw new IllegalArgumentException(
                "Invalid country code"
            );
        }

        return code;
    }

    public static String mic(String value) {
        if (value == null) {
            return null;
        }

        String code = value.strip()
            .toUpperCase(Locale.ROOT);

        if (!code.matches("[A-Z0-9]{4}")) {
            throw new IllegalArgumentException(
                "Invalid exchange MIC"
            );
        }

        return code;
    }
}
