package com.talep.data.migration.talep.common;

import java.math.BigDecimal;

public final class OracleNumberConverter {

    private static final long LEGACY_GENEL_KURUM_IL_ID = 82L;
    private static final long NEW_GENEL_KURUM_IL_ID = 0L;

    private OracleNumberConverter() {
    }

    public static Long toLongExact(BigDecimal value, String sourceColumn) {
        if (value == null) {
            return null;
        }

        try {
            return value.stripTrailingZeros().longValueExact();
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(
                    "Expected whole-number value for " + sourceColumn + " but got: " + value,
                    ex
            );
        }
    }

    public static Long toLongExact(String value, String sourceColumn) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String normalizedValue = value.trim();
        try {
            return new BigDecimal(normalizedValue).stripTrailingZeros().longValueExact();
        } catch (NumberFormatException | ArithmeticException ex) {
            throw new IllegalArgumentException(
                    "Expected numeric whole-number value for " + sourceColumn + " but got: " + value,
                    ex
            );
        }
    }

    public static Long toIlIdWithGenelKurumMapping(BigDecimal value, String sourceColumn) {
        return mapIlIdWithGenelKurumMapping(toLongExact(value, sourceColumn));
    }

    public static Long mapIlIdWithGenelKurumMapping(Long value) {
        if (value == null) {
            return null;
        }

        if (value == LEGACY_GENEL_KURUM_IL_ID) {
            return NEW_GENEL_KURUM_IL_ID;
        }

        return value;
    }
}
