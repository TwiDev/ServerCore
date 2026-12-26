/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MathUtilsTest {
    @Test
    void separatesThousands() {
        assertEquals("100", MathUtils.cutInt(100));
        assertEquals("1.234.567", MathUtils.cutLong(1_234_567));
        assertEquals("1.234,5", MathUtils.cutDouble(1234.56));
    }

    @Test
    void separatesThousandsOfNegativeNumbers() {
        assertEquals("-123", MathUtils.cutLong(-123));
        assertEquals("-1.234", MathUtils.cutLong(-1234));
    }

    @Test
    void splitsDurations() {
        assertArrayEquals(new int[] {1, 1, 1, 1}, MathUtils.getDiviseTime(86_400 + 3_600 + 60 + 1));
    }
}
