/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.utils;

import java.util.Random;

/** Writes numbers and picks random ones. */
public final class MathUtils {
    private MathUtils() {}

    /**
     * Shorten a number, for example {@code 1500} becomes {@code 1.5k}.
     *
     * @param value number to write
     * @return the short text
     */
    public static String getCompiledFormat(long value) {
        if (value >= 1000000000000000L) {
            return String.format("%.2fQ", (double) value / 1000000000000000.0);
        }
        if (value >= 1000000000000L) {
            return String.format("%.2fT", (double) value / 1000000000000.0);
        }
        if (value >= 1000000000L) {
            return String.format("%.2fB", (double) value / 1000000000.0);
        }
        if (value >= 1000000L) {
            return String.format("%.2fM", (double) value / 1000000.0);
        }
        if (value >= 1000L) {
            return String.format("%.1fk", (double) value / 1000.0);
        }
        return String.format("%d", value);
    }

    /**
     * Separate the thousands, for example {@code 1234567} becomes {@code 1.234.567}.
     *
     * @param value number to write
     * @return the text
     */
    public static String cutLong(long value) {
        String digits = Long.toString(value);
        // The group separator must not be placed right after the minus sign
        int firstDigit = value < 0 ? 1 : 0;

        StringBuilder result = new StringBuilder(digits);
        for (int i = digits.length() - 3; i > firstDigit; i -= 3) {
            result.insert(i, '.');
        }

        return result.toString();
    }

    /**
     * Separate the thousands.
     *
     * @param value number to write
     * @return the text
     */
    public static String cutInt(int value) {
        return cutLong(value);
    }

    /**
     * Separate the thousands and keep one decimal, for example {@code 1234.56} becomes {@code 1.234,5}.
     *
     * @param valueDouble number to write
     * @return the text
     */
    public static String cutDouble(double valueDouble) {
        long value = (long) valueDouble;
        int firstDecimal = (int) (Math.abs(valueDouble - value) * 10);

        return cutLong(value) + "," + firstDecimal;
    }

    /**
     * Split a duration.
     *
     * @param time duration in seconds
     * @return the days, hours, minutes and seconds
     */
    public static int[] getDiviseTime(Integer time) {
        long longVal = time.longValue();

        int days = (int) longVal / 86400;
        int hours = (int) (longVal - (days * 86400)) / 3600;
        int mins = (int) (longVal - ((days * 86400) + (hours * 3600))) / 60;
        int secs = (int) (longVal - ((days * 86400) + (hours * 3600) + (mins * 60)));

        return new int[] {days, hours, mins, secs};
    }

    /**
     * Pick a random integer.
     *
     * @param min lowest value
     * @param max highest value, included
     * @return a random value
     */
    public static int randInt(int min, int max) {
        Random rand = new Random();
        return rand.nextInt((max - min) + 1) + min;
    }

    /**
     * Pick a random number.
     *
     * @param min lowest value
     * @param max highest value, excluded
     * @return a random value
     */
    public static double randDouble(double min, double max) {
        Random r = new Random();
        return min + ((max - min) * r.nextDouble());
    }
}
