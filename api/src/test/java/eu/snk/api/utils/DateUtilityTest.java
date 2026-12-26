/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.utils;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DateUtilityTest {
    @Test
    void readsDurations() {
        assertEquals(30_000L, DateUtility.toTimeStamp("30s"));
        assertEquals(600_000L, DateUtility.toTimeStamp("10m"));
        assertEquals(7_200_000L, DateUtility.toTimeStamp("2h"));
        assertEquals(604_800_000L, DateUtility.toTimeStamp("7j"));
        assertEquals(-1L, DateUtility.toTimeStamp("perm"));
    }

    @Test
    void refusesInvalidDurations() {
        assertEquals(-2L, DateUtility.toTimeStamp(""));
        assertEquals(-2L, DateUtility.toTimeStamp("s"));
        assertEquals(-2L, DateUtility.toTimeStamp("abc"));
    }

    @Test
    void readsDatesWhateverTheirType() {
        Timestamp date = Timestamp.valueOf("2024-05-01 12:30:00");

        assertEquals(date.getTime(), DateUtility.toMillis(date));
        assertEquals(date.getTime(), DateUtility.toMillis(LocalDateTime.of(2024, 5, 1, 12, 30)));
        assertEquals(date.getTime(), DateUtility.toMillis("2024-05-01 12:30:00"));
        assertEquals(date.getTime(), DateUtility.toMillis(Long.toString(date.getTime())));
        assertEquals(-1L, DateUtility.toMillis(null));
        assertEquals(-1L, DateUtility.toMillis("unknown"));
    }
}
