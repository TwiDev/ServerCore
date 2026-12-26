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

/** Called when a player leaves his game profile, before his data is saved. */
public class PlayerUnloadProfileEvent extends Event {
    private static final HandlerList handlers = new HandlerList();

    private final SnkPlayer snkPlayer;
    private final Player player;

    /**
     * Create the event.
     *
     * @param player Bukkit player
     * @param snkPlayer player, with his data
     */
    public PlayerUnloadProfileEvent(Player player, SnkPlayer snkPlayer) {
        this.player = player;
        this.snkPlayer = snkPlayer;
    }

    /** {@return the Bukkit player} */
    public Player getPlayer() {
        return player;
    }

    /** {@return the player, with his data} */
    public SnkPlayer getSnkPlayer() {
        return snkPlayer;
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
