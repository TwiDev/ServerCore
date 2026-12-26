/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.moderator.tools;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.ui.CustomGUI;
import eu.snk.api.ui.inventory.InteractInventory;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.spigot.moderator.ModeratorTool;
import eu.snk.spigot.moderator.ModeratorTools;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;

/** Shows the sanctions of the player in front of the moderator. */
public class SanctionTool extends ModeratorTool {
    /** Create the tool. */
    public SanctionTool() {
        super(ModeratorTools.SANCTION_BOOK);
    }

    @Override
    protected void onInit(SnkPlayer snkPlayer, Player player, CustomItemStack customItemStack) {}

    @Override
    public void onInteract(SnkPlayer snkPlayer, Player player, Action action) {
        Entity result = getTargetEntity(player, 5);
        if (result instanceof Player target) {
            if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
                player.chat("/cmd infos " + target.getName() + " sanctions");
                return;
            }

            new SanctionCategoryInventory().openGui(player);
        } else {
            player.sendMessage(Lang.get("moderation.no-target"));
        }
    }

    /** Menu of the reasons of a sanction. Not finished. */
    public static class SanctionCategoryInventory extends CustomGUI {
        /** Create the menu. */
        public SanctionCategoryInventory() {
            super(6, Lang.get("sanction-menu.title"));
        }

        @Override
        protected void buildGui(SnkPlayer snkPlayer, InteractInventory interactInventory) {}
    }
}
