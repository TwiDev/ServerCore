/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.moderator;

import eu.snk.api.lang.Lang;
import eu.snk.spigot.moderator.tools.FreezeTool;
import eu.snk.spigot.moderator.tools.InfosTool;
import eu.snk.spigot.moderator.tools.InventoryTool;
import eu.snk.spigot.moderator.tools.PlayerFinderTool;
import eu.snk.spigot.moderator.tools.SanctionTool;
import eu.snk.spigot.moderator.tools.ServerFinderTool;
import eu.snk.spigot.moderator.tools.VanishTool;
import lombok.Getter;
import org.bukkit.Material;

/** Items given to a moderator on duty. */
@Getter
public enum ModeratorTools {
    /** Teleports to a player. */
    PLAYER_FINDER(0, Material.COMPASS, Lang.get("moderator-tools.player-finder"), PlayerFinderTool.class),
    /** Shows the information of a player. */
    PLAYER_INFO(1, Material.PAPER, Lang.get("moderator-tools.player-info"), InfosTool.class),
    /** Shows the sanctions of a player. */
    SANCTION_BOOK(2, Material.ENCHANTED_BOOK, Lang.get("moderator-tools.sanction-book"), SanctionTool.class),
    /** Moves to another server. */
    SERVER_FINDER(4, Material.COMMAND_BLOCK, Lang.get("moderator-tools.server-finder"), ServerFinderTool.class),
    /** Hides or shows the moderator. */
    VANISH_TOGGLE(5, Material.ENDER_EYE, Lang.get("moderator-tools.vanish-toggle"), VanishTool.class),
    /** Opens the inventory of a player. */
    INVENTORY(7, Material.CHEST, Lang.get("moderator-tools.inventory"), InventoryTool.class),
    /** Prevents a player from moving. Not finished. */
    FREEZE(8, Material.ICE, Lang.get("moderator-tools.freeze"), FreezeTool.class);

    /** Place of the item in the inventory. */
    private final int slot;
    /** Material of the item. */
    private final Material material;
    /** Name of the item. */
    private final String displayName;
    /** Class of the tool. */
    private final Class<? extends ModeratorTool> toolClass;
    /** Tool, created by {@link #init()}. */
    private ModeratorTool moderatorTool = null;

    ModeratorTools(int slot, Material material, String displayName, Class<? extends ModeratorTool> toolClass) {
        this.slot = slot;
        this.material = material;
        this.displayName = displayName;
        this.toolClass = toolClass;
    }

    /** Create the tool. */
    public void init() {
        try {
            moderatorTool = toolClass.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to create the tool " + this, e);
        }
    }
}
