/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.moderator.tools;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.spigot.moderator.ModeratorTool;
import eu.snk.spigot.moderator.ModeratorTools;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;

/** Opens the inventory of the player in front of the moderator. */
public class InventoryTool extends ModeratorTool {
    /** Create the tool. */
    public InventoryTool() {
        super(ModeratorTools.INVENTORY);
    }

    @Override
    protected void onInit(SnkPlayer snkPlayer, Player player, CustomItemStack customItemStack) {}

    @Override
    public void onInteract(SnkPlayer snkPlayer, Player player, Action action) {
        Entity result = getTargetEntity(player, 5);
        if (result instanceof Player target) {
            player.openInventory(target.getInventory());
        } else {
            player.sendMessage(Lang.get("moderation.no-target"));
        }
    }
}
