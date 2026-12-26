/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.drivers.sql;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLResultTest {
    @Test
    void readsNumbersWhateverTheirType() {
        assertEquals(42, new SQLResult(42L).getInt());
        assertEquals(42, new SQLResult("42").getInt());
        assertEquals(1.5, new SQLResult("1.5").getDouble());
        assertEquals(9007199254740993L, new SQLResult("9007199254740993").getLong());
    }

    @Test
    void returnsMinusOneWithoutNumber() {
        assertEquals(-1, new SQLResult("abc").getInt());
        assertEquals(-1L, SQLResult.NULL.getLong());
    }

    @Test
    void acceptsMissingValues() {
        assertTrue(SQLResult.NULL.isNull());
        assertNull(SQLResult.NULL.getString());
        assertNull(SQLResult.NULL.getTimestamp());
    }

    @Test
    void readsDates() {
        LocalDateTime date = LocalDateTime.of(2024, 5, 1, 12, 30);

        assertEquals(Timestamp.valueOf(date), new SQLResult(date).getTimestamp());
        assertEquals(Timestamp.valueOf(date), new SQLResult("2024-05-01 12:30:00").getTimestamp());
    }
}
