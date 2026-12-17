package com.ipoframe.ipocore.security.domain;

import java.util.Locale;
import java.util.regex.Pattern;

public final class IsinValidator {

    private static final Pattern FORMAT =
        Pattern.compile("^[A-Z]{2}[A-Z0-9]{9}[0-9]$");

    private IsinValidator() {
    }

    public static String normalizeOptional(String isin) {

        if (isin == null || isin.isBlank()) {
            return null;
        }

        String normalized =
            isin.strip().toUpperCase(Locale.ROOT);

        if (!isValid(normalized)) {
            throw new IllegalArgumentException(
                "Invalid ISIN format or checksum"
            );
        }

        return normalized;
    }

    public static boolean isValid(String isin) {

        if (isin == null
                || !FORMAT.matcher(isin).matches()) {
            return false;
        }

        StringBuilder expanded = new StringBuilder();

        for (char character : isin.toCharArray()) {

            if (character >= 'A' && character <= 'Z') {
                expanded.append(character - 'A' + 10);
            } else {
                expanded.append(character);
            }
        }

        int sum = 0;
        boolean doubleDigit = false;

        for (int index = expanded.length() - 1;
                index >= 0;
                index--) {

            int digit = expanded.charAt(index) - '0';

            if (doubleDigit) {

                digit *= 2;

                if (digit > 9) {
                    digit -= 9;
                }
            }

            sum += digit;
            doubleDigit = !doubleDigit;
        }

        return sum % 10 == 0;
    }
}
