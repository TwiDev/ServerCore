/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.utils;

import eu.snk.api.lang.Lang;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Locale;

/** Reads and writes dates and durations. A date is a number of milliseconds, and -1 means "never" or "permanent". */
public final class DateUtility {
    private DateUtility() {}

    /**
     * Convert a duration typed by a moderator into milliseconds.
     *
     * @param timeArgs duration: 30s, 10m, 2h, 7j or perm
     * @return the duration in milliseconds, -1 if it is permanent, -2 if it is not valid
     */
    public static long toTimeStamp(String timeArgs) {
        try {
            if (timeArgs.equals("perm")) {
                return -1L;
            } else if (timeArgs.endsWith("s")) {
                return Integer.parseInt(timeArgs.substring(0, timeArgs.length() - 1)) * 1000L;
            } else if (timeArgs.endsWith("m")) {
                return Integer.parseInt(timeArgs.substring(0, timeArgs.length() - 1)) * 60000L;
            } else if (timeArgs.endsWith("h")) {
                return Integer.parseInt(timeArgs.substring(0, timeArgs.length() - 1)) * 3600000L;
            } else if (timeArgs.endsWith("j")) {
                return Integer.parseInt(timeArgs.substring(0, timeArgs.length() - 1)) * 86400000L;
            }

        } catch (NumberFormatException ignored) {}

        return -2L;
    }

    /**
     * Compute a date in the future.
     *
     * @param timeArgs duration in milliseconds, or -1
     * @return the date, or -1 if the duration is permanent
     */
    public static long addToCurrentTimeStamp(long timeArgs) {
        long durationTime = getCurrentTimeStamp();

        if (timeArgs == -1L) return -1L;

        return durationTime + timeArgs;
    }

    /**
     * Add two durations.
     *
     * @param timeArgs1 first duration in milliseconds, or -1
     * @param timeArgs2 second duration in milliseconds, or -1
     * @return the total, or -1 if one of them is permanent
     */
    public static long sumTimeStamp(long timeArgs1, long timeArgs2) {
        if (timeArgs1 == -1L || timeArgs2 == -1L) return -1L;

        return timeArgs1 + timeArgs2;
    }

    /** {@return the current date} */
    public static long getCurrentTimeStamp() {
        return System.currentTimeMillis();
    }

    /**
     * Check if a text is an integer.
     *
     * @param value text to check
     * @return if the text can be read as an int
     */
    public static boolean isANumber(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    /**
     * Read a date column, whatever its type in the database.
     *
     * @param value date, timestamp in milliseconds or text
     * @return the timestamp in milliseconds, -1 if the value is missing or is not a date
     */
    public static long toMillis(Object value) {
        if (value == null) return -1L;
        if (value instanceof Date) return ((Date) value).getTime();
        if (value instanceof Number) return ((Number) value).longValue();
        // Type returned by the recent MySQL drivers for the DATETIME columns
        if (value instanceof LocalDateTime) return Timestamp.valueOf((LocalDateTime) value).getTime();

        String text = value.toString();
        try {
            return text.matches("\\d+") ? Long.parseLong(text) : Timestamp.valueOf(text).getTime();
        } catch (IllegalArgumentException e) {
            return -1L;
        }
    }

    /**
     * Write a date in French.
     *
     * @param time date in milliseconds
     * @return the day and the time, or {@code permanent} if the date is negative
     */
    public static String getMessage(long time) {
        if (time < 0) {
            return Lang.get("time.permanent");
        } else {
            DateFormat dateFormat = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.FRANCE);

            return dateFormat.format(new Date(time));
        }
    }
}
