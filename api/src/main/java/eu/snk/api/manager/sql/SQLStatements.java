/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.sql;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * Writes the SQL requests of {@link SQLManager}.
 *
 * <p>Only the names of the tables and columns are written in the text: they come from the code, never from a player. The values are
 * always replaced by {@code ?}.
 */
public final class SQLStatements {
    private SQLStatements() {}

    /**
     * {@return the {@code SELECT} request}
     *
     * @param table name of the table
     * @param clause end of the request, for example {@code WHERE squad_name = ?}, or null to read every row
     */
    public static String select(String table, String clause) {
        return "SELECT * FROM " + quote(table) + (clause != null ? " " + clause : "");
    }

    /**
     * {@return the {@code INSERT} request, with one parameter for each column}
     *
     * @param table name of the table
     * @param columns columns to fill
     */
    public static String insert(String table, Collection<String> columns) {
        String names = columns.stream().map(SQLStatements::quote).collect(Collectors.joining(", "));
        String values = String.join(", ", Collections.nCopies(columns.size(), "?"));

        return "INSERT INTO " + quote(table) + " (" + names + ") VALUES (" + values + ")";
    }

    /**
     * {@return the {@code UPDATE} request: the parameters are the new values, then the key}
     *
     * @param table name of the table
     * @param columns columns to change
     * @param key column which identifies the row
     */
    public static String update(String table, Collection<String> columns, String key) {
        String assignments = columns.stream().map(SQLStatements::equal).collect(Collectors.joining(", "));

        return "UPDATE " + quote(table) + " SET " + assignments + " WHERE " + equal(key);
    }

    /**
     * {@return the {@code DELETE} request, whose parameter is the key}
     *
     * @param table name of the table
     * @param key column which identifies the row
     */
    public static String delete(String table, String key) {
        return "DELETE FROM " + quote(table) + " WHERE " + equal(key);
    }

    /**
     * {@return the clause which selects the rows with a given value, for example {@code WHERE `squad_name` = ?}}
     *
     * @param column name of a column
     */
    public static String where(String column) {
        return "WHERE " + equal(column);
    }

    private static String equal(String column) {
        return quote(column) + " = ?";
    }

    private static String quote(String name) {
        return "`" + name + "`";
    }
}
