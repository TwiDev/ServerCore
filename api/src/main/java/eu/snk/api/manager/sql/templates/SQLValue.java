/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.sql.templates;

import eu.snk.api.manager.sql.templates.models.DefaultsHolders;
import lombok.Getter;

import java.util.Objects;

/**
 * Value of a column which depends on the context: the name of the player, the address of the server...
 *
 * <p>It refers to a placeholder, replaced by its value when a row is created.
 *
 * @param <T> type of the value
 */
public class SQLValue<T> {
    /** Placeholder which gives the default value. */
    @Getter private final SQLPlaceHolders placeHolders;

    /** Current value, or null. */
    @Getter private T value;

    /**
     * Create a value which depends on the context.
     *
     * @param placeHolders placeholder which gives the default value
     */
    public SQLValue(SQLPlaceHolders placeHolders) {
        this.placeHolders = placeHolders;
    }

    /**
     * Create a constant value.
     *
     * @param value value which does not depend on a placeholder
     */
    public SQLValue(T value) {
        this.placeHolders = DefaultsHolders.NONE;
        this.value = value;
    }

    /**
     * Change the value.
     *
     * @param value new value, read from the database or from a placeholder
     */
    @SuppressWarnings("unchecked")
    public void setValue(Object value) {
        this.value = (T) value;
    }

    /**
     * Get the raw value of an object which may be wrapped into a {@link SQLValue}.
     *
     * @param value raw value or SQLValue
     * @return raw value
     */
    public static Object unwrap(Object value) {
        return value instanceof SQLValue<?> ? ((SQLValue<?>) value).getValue() : value;
    }

    @Override
    public boolean equals(Object obj) {
        return Objects.equals(value, unwrap(obj));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
