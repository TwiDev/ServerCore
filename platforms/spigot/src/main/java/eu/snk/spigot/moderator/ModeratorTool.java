/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.moderator;

import eu.snk.api.players.SnkPlayer;
import eu.snk.api.utils.CustomItemStack;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

import java.util.Collection;

/** Item given to a moderator on duty. */
public abstract class ModeratorTool {
    private final ModeratorTools tool;

    /**
     * Create the tool.
     *
     * @param tool description of the item
     */
    public ModeratorTool(ModeratorTools tool) {
        this.tool = tool;
    }

    /**
     * Finish the item before giving it.
     *
     * @param snkPlayer player
     * @param player Bukkit player
     * @param customItemStack item to change
     */
    protected abstract void onInit(SnkPlayer snkPlayer, Player player, CustomItemStack customItemStack);
    /**
     * Use the tool.
     *
     * @param snkPlayer player
     * @param player Bukkit player
     * @param action left or right click, in the air or on a block
     */
    public abstract void onInteract(SnkPlayer snkPlayer, Player player, Action action);

    /**
     * Create the item.
     *
     * @param snkPlayer player
     * @param player Bukkit player
     * @return the item
     */
    public CustomItemStack getItem(SnkPlayer snkPlayer, Player player) {
        CustomItemStack customItemStack = new CustomItemStack(tool.getMaterial()).setName(tool.getDisplayName());
        ItemMeta itemMeta = customItemStack.getItemMeta();
        itemMeta.setLocalizedName(tool.toString());
        customItemStack.setItemMeta(itemMeta);
        this.onInit(snkPlayer, player, customItemStack);
        return customItemStack;
    }

    /**
     * Give the item.
     *
     * @param snkPlayer player
     * @param player Bukkit player
     */
    public void setItem(SnkPlayer snkPlayer, Player player) {
        player.getInventory().setItem(tool.getSlot(), this.getItem(snkPlayer, player));
    }

    /** {@return the description of the item} */
    public ModeratorTools getTool() {
        return tool;
    }

    /**
     * Find what the player is looking at.
     *
     * @param player player
     * @param range maximum distance, in blocks
     * @return the entity, or null
     */
    public Entity getTargetEntity(Player player, int range) {
        Collection<Entity> entities = player.getWorld().getEntitiesByClass(Entity.class);
        Location targetLocation = player.getEyeLocation();
        Vector direction = targetLocation.getDirection();

        for (int i = 0; i < range; i++) {
            targetLocation.add(direction);

            for (Entity entity : entities) {
                if (entity.getUniqueId().equals(player.getUniqueId())) continue;
                if (entity.getLocation().distanceSquared(targetLocation) < 2.0) return entity;
            }
        }

        return null;
    }
}
