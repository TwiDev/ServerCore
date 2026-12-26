/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.moderators;

import eu.snk.api.lang.Lang;

/** Types of sanctions. */
public enum SanctionType {
    /** The player cannot join the network. */
    BAN(1, Lang.get("sanction-types.ban")),
    /** The player cannot use the chat. */
    MUTE(2, Lang.get("sanction-types.mute")),
    /** The player is only warned. */
    WARN(3, Lang.get("sanction-types.warn")),
    /** The player is disconnected, but can come back. */
    KICK(4, Lang.get("sanction-types.kick"));

    /**
     * Find a type.
     *
     * @param id identifier of the type
     * @return the type, or null
     */
    public static SanctionType getSanctionType(int id) {
        for (SanctionType st : values())
            if (st.getID() == id) return st;

        return null;
    }

    /**
     * Find a type.
     *
     * @param name name of the type, in any case
     * @return the type, or null
     */
    public static SanctionType getSanctionType(String name) {
        name = name.toUpperCase();

        for (SanctionType st : values())
            if (st.getName().equals(name)) return st;

        return null;
    }

    final int id;
    final String displayName;

    SanctionType(int id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    /** {@return the identifier of the type} */
    public int getID() {
        return id;
    }

    /** {@return the name saved in the database} */
    public String getName() {
        return this.toString();
    }

    /** {@return the name displayed to the players} */
    public String getDisplayName() {
        return displayName;
    }
}
