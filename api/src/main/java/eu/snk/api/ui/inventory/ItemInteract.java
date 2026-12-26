/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.inventory;

import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;

/** Action of an item held in the hand. */
public interface ItemInteract {
    /**
     * Called when a player uses the item.
     *
     * @param player player who holds the item
     * @param action left or right click, in the air or on a block
     */
    void onInteract(Player player, Action action);
}
