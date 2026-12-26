/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.moderators;

/** Actions written in the logs of the moderators. */
public enum Actions {
    /** The moderator has banned a player. */
    BAN("ban"),
    /** The moderator has muted a player. */
    MUTE("mute"),
    /** The moderator has kicked a player. */
    KICK("kick"),
    /** The moderator has warned a player. */
    WARN("warn");

    final String name;

    Actions(String name) {
        this.name = name;
    }

    /** {@return the name saved in the database} */
    public String getName() {
        return name;
    }

    /**
     * Find an action.
     *
     * @param name name saved in the database
     * @return the action, or null
     */
    public static Actions getAction(String name) {
        for (Actions action : Actions.values()) {
            if (action.getName().equalsIgnoreCase(name)) {
                return action;
            }
        }
        return null;
    }
}
