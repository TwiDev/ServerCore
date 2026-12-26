/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.events;

import eu.snk.api.players.SnkPlayer;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** Called when a player has chosen a game profile, and his data can be used. */
public class PlayerLoadProfileEvent extends Event {
    private static final HandlerList handlers = new HandlerList();

    private final SnkPlayer snkPlayer;

    /**
     * Create the event.
     *
     * @param snkPlayer player who has chosen a profile
     */
    public PlayerLoadProfileEvent(SnkPlayer snkPlayer) {
        this.snkPlayer = snkPlayer;
    }

    /** {@return the player who has chosen a profile} */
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
