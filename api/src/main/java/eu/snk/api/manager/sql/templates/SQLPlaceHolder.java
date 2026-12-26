/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.sql.templates;

import lombok.Getter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Values given to the placeholders of a template when a row is created.
 *
 * @see SQLValue
 */
public class SQLPlaceHolder {
    /** Value of each placeholder. */
    @Getter private final Map<SQLPlaceHolders, Object> vars;

    /**
     * Give a value to several placeholders.
     *
     * @param vars value of each placeholder
     */
    public SQLPlaceHolder(Map<SQLPlaceHolders, Object> vars) {
        this.vars = Collections.unmodifiableMap(new HashMap<>(vars));
    }

    /**
     * Give a value to a single placeholder.
     *
     * @param placeHolder placeholder
     * @param value its value
     */
    public SQLPlaceHolder(SQLPlaceHolders placeHolder, Object value) {
        this(Collections.singletonMap(placeHolder, value));
    }
}
