/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players.data.quests;

/** Name of the state of a quest. Each project declares its own keys. */
public interface QuestsDataKey {
    /** {@return the name used to save the state} */
    String getName();

    /** {@return if the state does not need to be saved} */
    default boolean isTemp() {
        return false;
    }
}
