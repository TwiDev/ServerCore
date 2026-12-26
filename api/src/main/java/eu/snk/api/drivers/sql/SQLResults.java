/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.drivers.sql;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Rows returned by a request, copied in memory. The connection is already given back to the pool.
 *
 * <pre>{@code
 * for (SQLRow row : sql.query("SELECT squad_name, squad_level FROM members_squad")) {
 *     String name = row.getColumn("squad_name").getString();
 *     long level = row.getColumn("squad_level").getLong();
 * }
 * }</pre>
 */
public final class SQLResults implements Iterable<SQLRow> {
    private static final SQLResults EMPTY = new SQLResults(Collections.emptyList());

    private final List<SQLRow> rows;

    private SQLResults(List<SQLRow> rows) {
        this.rows = Collections.unmodifiableList(rows);
    }

    /** {@return a result without rows} */
    static SQLResults empty() {
        return EMPTY;
    }

    /**
     * Copy every row of a JDBC result.
     *
     * @param resultSet JDBC result, placed before the first row
     * @return the copied rows
     * @throws SQLException if the result cannot be read
     */
    static SQLResults read(ResultSet resultSet) throws SQLException {
        ResultSetMetaData metaData = resultSet.getMetaData();
        List<SQLRow> rows = new ArrayList<>();

        while (resultSet.next()) {
            // SQL does not distinguish upper and lower case
            Map<String, SQLResult> columns = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            for (int i = 1; i <= metaData.getColumnCount(); i++) {
                columns.put(metaData.getColumnLabel(i), new SQLResult(resultSet.getObject(i)));
            }

            rows.add(new SQLRow(columns));
        }

        return new SQLResults(rows);
    }

    /** {@return every row, in the order given by the database} */
    public List<SQLRow> getRows() {
        return rows;
    }

    /** {@return the number of rows} */
    public int size() {
        return rows.size();
    }

    /** {@return if there is no row} */
    public boolean isEmpty() {
        return rows.isEmpty();
    }

    /**
     * Read a column of the first row.
     *
     * @param column name of the column
     * @return the value, null-valued if there is no row or no such column
     */
    public SQLResult getColumn(String column) {
        return rows.isEmpty() ? SQLResult.NULL : rows.get(0).getColumn(column);
    }

    /** {@return the rows as a stream} */
    public Stream<SQLRow> stream() {
        return rows.stream();
    }

    @Override
    public Iterator<SQLRow> iterator() {
        return rows.iterator();
    }
}
