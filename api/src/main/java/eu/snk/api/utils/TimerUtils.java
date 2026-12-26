/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.utils;

import eu.snk.api.lang.Lang;

/** Writes durations. */
public final class TimerUtils {
    private TimerUtils() {}

    /**
     * Write a duration as {@code 05:09}.
     *
     * @param time duration in seconds
     * @return the minutes and the seconds
     */
    public static String getTimeFormated(int time) {
        int minutes = time / 60;
        int secondes = time - (minutes * 60);
        return (minutes < 10 ? "0" : "") + minutes + ":" + (secondes < 10 ? "0" : "") + secondes;
    }

    /**
     * Write a duration as {@code 2d 3h 10m} or {@code 10m 5s}.
     *
     * @param seconds duration in seconds
     * @return the text, without the seconds from one day
     */
    public static String getTimeCooldown(int seconds) {
        int[] times = MathUtils.getDiviseTime(seconds);
        return Lang.get("time.duration", "days", times[0] > 0 ? Lang.get("time.days", "value", times[0]) : "", "hours",
                times[1] > 0 ? Lang.get("time.hours", "value", times[1]) : "", "minutes", times[2], "seconds",
                times[0] > 0 ? "" : Lang.get("time.seconds", "value", times[3]));
    }
}
