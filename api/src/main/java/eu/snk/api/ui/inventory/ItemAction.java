/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.inventory;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

/** Action of an item, which depends on the button of the mouse. */
public interface ItemAction {
    /**
     * Called when a player clicks on the item.
     *
     * @param player player who clicked
     * @param clickType button of the mouse
     */
    void onClick(Player player, ClickType clickType);
}
