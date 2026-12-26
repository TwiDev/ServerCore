/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.squad.parameters;

/** Parameters that the leader of a squad can change. */
public enum SquadParameters {
    /** Name displayed to the players. */
    DISPLAY_NAME("default"),
    /** Color of the name. */
    COLOR_NAME("none"),
    /** Description. */
    DESCRIPTION("Aucune description"),
    /** Banner. */
    BANNER("none"),
    /** Who can join, see {@link InviteType}. */
    INVITE_TYPE(InviteType.OPEN.toString());

    final String defaultValue;

    SquadParameters(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    /** {@return the value of the new squads} */
    public String getDefaultValue() {
        return defaultValue;
    }

    /** Who can join a squad. */
    public enum InviteType {
        /** Every player. */
        OPEN,
        /** Only after a request. */
        CLOSED,
        /** Nobody. */
        CLOSED_WITHOUT_INVITE;
    }
}
