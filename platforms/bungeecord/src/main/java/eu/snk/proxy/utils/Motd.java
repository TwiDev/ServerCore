/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.utils;

import eu.snk.api.lang.Lang;

/** Descriptions of the network in the list of the servers. */
public final class Motd {
    private static final int LENGTH = 45;

    /** First line. */
    public static final String DEFAULT_TITLE;

    /** Second line. */
    public static final String DEFAULT_SUBTITLE;
    /** First line for the players whose version is not supported. */
    public static final String OUTDATED_TITLE;
    /** Second line for the players whose version is not supported. */
    public static final String OUTDATED_SUBTITLE;

    private Motd() {}

    static {
        DEFAULT_TITLE = Lang.get("motd.title");
        DEFAULT_SUBTITLE = Lang.get("motd.subtitle");

        OUTDATED_TITLE = Lang.get("motd.outdated-title");
        OUTDATED_SUBTITLE = Lang.get("motd.outdated-subtitle");
    }

    /**
     * Center a line.
     *
     * @param message text to center
     * @return the text, with spaces before it
     */
    public static String formatted(String message) {
        int c = message.length();
        boolean skip = false;

        for (int i = 0; i < message.length(); i++) {
            if (message.charAt(i) == '§') {
                c -= 1;
                skip = true;
                continue;
            }

            if (skip) {
                c -= 1;
                skip = false;
            }
        }

        int b = (LENGTH - c) / 2 + 1;

        return " ".repeat(b) + message;
    }
}
