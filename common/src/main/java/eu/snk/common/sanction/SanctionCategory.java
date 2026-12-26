/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.sanction;

import eu.snk.api.lang.Lang;

/** Categories of the menu used to sanction a player. */
public enum SanctionCategory {
    /** Messages in the chat. */
    MESSAGE(Lang.get("sanction-categories.message")),
    /** Behaviour in game. */
    GAMEPLAY(Lang.get("sanction-categories.gameplay")),
    /** Cheats. */
    CHEAT(Lang.get("sanction-categories.cheat")),
    /** Abuses. */
    ABUSE(Lang.get("sanction-categories.abuse"));

    final String name;

    SanctionCategory(String name) {
        this.name = name;
    }

    /** {@return the name displayed in the menu} */
    public String getName() {
        return name;
    }
}
