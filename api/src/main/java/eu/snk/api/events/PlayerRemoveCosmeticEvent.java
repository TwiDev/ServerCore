/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.events;

import eu.snk.api.players.SnkPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

/** Called when a player takes off a cosmetic. */
public class PlayerRemoveCosmeticEvent extends Event {
    private static final HandlerList handlers = new HandlerList();

    private final ItemStack itemStack;

    private final Player player;

    private final SnkPlayer snkPlayer;

    /**
     * Create the event.
     *
     * @param snkPlayer player, with his data
     * @param player Bukkit player
     * @param itemStack removed cosmetic
     */
    public PlayerRemoveCosmeticEvent(SnkPlayer snkPlayer, Player player, ItemStack itemStack) {
        this.snkPlayer = snkPlayer;
        this.player = player;
        this.itemStack = itemStack;
    }

    /** {@return the player, with his data} */
    public SnkPlayer getSnkPlayer() {
        return snkPlayer;
    }

    /** {@return the removed cosmetic} */
    public ItemStack getItemStack() {
        return itemStack;
    }

    /** {@return the Bukkit player} */
    public Player getPlayer() {
        return player;
    }

    /** {@return the listeners of this event} */
    public HandlerList getHandlers() {
        return handlers;
    }

    /** {@return the listeners of this event, needed by Bukkit} */
    public static HandlerList getHandlerList() {
        return handlers;
    }
}
