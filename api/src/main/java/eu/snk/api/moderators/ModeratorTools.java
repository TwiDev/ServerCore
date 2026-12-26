/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.moderators;

import eu.snk.api.lang.Lang;
import eu.snk.api.utils.CustomItemStack;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;

/** First version of the items given to a moderator on duty. SNK Core uses its own list. */
public enum ModeratorTools {
    /** Teleport to a random player. */
    RANDOM_TP(0, new CustomItemStack(Material.COMPASS).setName(Lang.get("moderator-items.random-teleport"))),
    /** Show the information of a player. */
    INFORMATION(1, new CustomItemStack(Material.PAPER).setName(Lang.get("moderator-items.information"))),
    /** Show the sanctions of a player. */
    HISTORY_SANCTION(2, new CustomItemStack(Material.ENCHANTED_BOOK).setName(Lang.get("moderator-items.sanctions"))),
    /** Push a player, to check if he cheats against the knockback. */
    ANTI_KB(3,
            new CustomItemStack(Material.STICK)
                    .setName(Lang.get("moderator-items.anti-knockback"))
                    .addCustomEnchantment(Enchantment.KNOCKBACK, 2)),
    /** Move to another server. */
    SWITCH_SERVER(4, new CustomItemStack(Material.SKELETON_SKULL).setName(Lang.get("moderator-items.change-server"))),
    /** Count the clicks per second of a player. */
    CPS(6, new CustomItemStack(Material.CLOCK).setName(Lang.get("moderator-items.cps-counter"))),
    /** Open the inventory of a player. */
    INVENTORY(7, new CustomItemStack(Material.CHEST).setName(Lang.get("moderator-items.inventory"))),
    /** Prevent a player from moving. */
    FREEZE(8, new CustomItemStack(Material.PACKED_ICE).setName(Lang.get("moderator-items.freeze")));

    private final CustomItemStack CustomItemStack;
    private final int slot;

    ModeratorTools(int slot, CustomItemStack CustomItemStack) {
        this.CustomItemStack = CustomItemStack;
        this.slot = slot;
    }

    /** {@return the item} */
    public CustomItemStack getCustomItemStack() {
        return CustomItemStack;
    }

    /** {@return the place of the item in the inventory} */
    public int getSlot() {
        return slot;
    }

    /**
     * Give every item to a player.
     *
     * @param player moderator who receives the items
     */
    public static void setModeratorInventory(Player player) {
        player.getInventory().clear();
        for (ModeratorTools moderatorTools : ModeratorTools.values()) {
            player.getInventory().setItem(moderatorTools.getSlot(), moderatorTools.getCustomItemStack());
        }
    }
}
