/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.inventory;

import org.bukkit.entity.Player;

/** Action of an item, the same for every button of the mouse. */
public interface ItemSimpleAction {
    /**
     * Called when a player clicks on the item.
     *
     * @param player player who clicked
     */
    void onClick(Player player);
}
