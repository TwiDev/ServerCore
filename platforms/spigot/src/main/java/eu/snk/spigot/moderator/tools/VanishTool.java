/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.moderator.tools;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.spigot.moderator.ModeratorModManager;
import eu.snk.spigot.moderator.ModeratorTool;
import eu.snk.spigot.moderator.ModeratorTools;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** Hides or shows the moderator. */
public class VanishTool extends ModeratorTool {
    /** Create the tool. */
    public VanishTool() {
        super(ModeratorTools.VANISH_TOGGLE);
    }

    @Override
    protected void onInit(SnkPlayer snkPlayer, Player player, CustomItemStack customItemStack) {}

    @Override
    public void onInteract(SnkPlayer snkPlayer, Player player, Action action) {
        SnkPlayerModerator snkPlayerModerator = SnkAPI.get().getModeratorManager().getModerator(snkPlayer);
        if (snkPlayerModerator == null) return;

        boolean isVanish = snkPlayerModerator.isVanish();
        ModeratorModManager.setVanish(snkPlayerModerator, player, !isVanish, true);
        ItemStack itemStack = player.getInventory().getItem(getTool().getSlot());
        if (itemStack == null) return;
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) return;
        itemMeta.setDisplayName(Lang.get("moderation.vanish.item", "state",
                isVanish ? Lang.get("moderation.vanish.item-disabled") : Lang.get("moderation.vanish.item-enabled")));
        itemStack.setItemMeta(itemMeta);
    }
}
