/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.drivers.sql;

import java.util.Map;

/**
 * One row of a request.
 */
public final class SQLRow {
    private final Map<String, SQLResult> columns;

    /**
     * Create a row.
     *
     * @param columns value of each column, by name
     */
    SQLRow(Map<String, SQLResult> columns) {
        this.columns = columns;
    }

    /**
     * {@return the value, null-valued if the column does not exist}
     *
     * @param column name of the column
     */
    public SQLResult getColumn(String column) {
        return columns.getOrDefault(column, SQLResult.NULL);
    }
}
