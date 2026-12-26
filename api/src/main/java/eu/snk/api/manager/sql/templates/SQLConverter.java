/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.sql.templates;

/**
 * Converts the values between the database, Redis and the fields of the templates.
 *
 * <p>The same number can be an {@code Integer} in MySQL, a text in Redis and a {@code long} in Java.
 */
final class SQLConverter {
    private SQLConverter() {}

    /**
     * Convert a value to the type of a field.
     *
     * @param value value to convert, or null
     * @param type type of the field
     * @return the converted value, or the value itself if there is no conversion for this type
     * @throws NumberFormatException if a number is expected and the value is not a number
     */
    static Object convert(Object value, Class<?> type) {
        if (value == null || type.isInstance(value)) return value;

        if (type == String.class) return value.toString();
        if (type == long.class || type == Long.class) {
            return value instanceof Number ? ((Number) value).longValue() : Long.parseLong(value.toString());
        }
        if (type == int.class || type == Integer.class) {
            return value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(value.toString());
        }
        if (type == double.class || type == Double.class) {
            return value instanceof Number ? ((Number) value).doubleValue() : Double.parseDouble(value.toString());
        }
        if (type == boolean.class || type == Boolean.class) {
            return value instanceof Number ? ((Number) value).intValue() != 0 : Boolean.parseBoolean(value.toString());
        }

        return value;
    }
}
