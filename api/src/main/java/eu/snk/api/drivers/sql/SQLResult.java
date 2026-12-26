/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.drivers.sql;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Value of one column. The numeric getters return {@code -1} when the value is missing or is not a number.
 */
public final class SQLResult {
    /** Missing value. */
    static final SQLResult NULL = new SQLResult(null);

    private final Object value;

    /**
     * Create a value.
     *
     * @param value value given by the JDBC driver
     */
    SQLResult(Object value) {
        this.value = value;
    }

    /** {@return the raw value, or null} */
    public Object get() {
        return value;
    }

    /** {@return if the column is empty or missing} */
    public boolean isNull() {
        return value == null;
    }

    /** {@return the value as text, or null} */
    public String getString() {
        return value != null ? value.toString() : null;
    }

    /** {@return the value as an int, -1 if it is not a number} */
    public int getInt() {
        return toNumber(-1).intValue();
    }

    /** {@return the value as a long, -1 if it is not a number} */
    public long getLong() {
        return toNumber(-1L).longValue();
    }

    /** {@return the value as a double, -1 if it is not a number} */
    public double getDouble() {
        return toNumber(-1D).doubleValue();
    }

    private Number toNumber(Number defaultValue) {
        if (value instanceof Number) return (Number) value;
        if (value == null) return defaultValue;

        String text = value.toString();
        try {
            // A long loses digits when it is read as a double
            return text.indexOf('.') < 0 ? (Number) Long.valueOf(text) : (Number) Double.valueOf(text);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** {@return the value as a date, or null} */
    public Timestamp getTimestamp() {
        if (value == null || value instanceof Timestamp) return (Timestamp) value;
        // Type returned by the recent MySQL drivers for the DATETIME columns
        if (value instanceof LocalDateTime) return Timestamp.valueOf((LocalDateTime) value);

        return Timestamp.valueOf(value.toString());
    }
}
