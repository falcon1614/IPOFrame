package com.ipoframe.ipocore.shared.persistence;

public final class SearchPatterns {

    private static final int MAX_LENGTH = 200;

    private SearchPatterns() {
    }

    public static String contains(String input) {

        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException(
                "Search term must not be blank"
            );
        }

        String value = input.strip();

        if (value.codePointCount(0, value.length())
                > MAX_LENGTH) {

            throw new IllegalArgumentException(
                "Search term must not exceed 200 characters"
            );
        }

        String escaped = value
            .replace("!", "!!")
            .replace("%", "!%")
            .replace("_", "!_");

        return "%" + escaped + "%";
    }
}
