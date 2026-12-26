/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.drivers.sql;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Turns one row of a result into an object.
 *
 * @param <T> type of the object
 */
@FunctionalInterface
public interface RowMapper<T> {
    /**
     * Read the current row. The implementation must not move the cursor of the result set.
     *
     * @param row result set placed on the row to read
     * @return the object built from the row
     * @throws SQLException if a column cannot be read
     */
    T map(ResultSet row) throws SQLException;
}
