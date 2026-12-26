/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.moderators;

import eu.snk.api.players.SnkPlayer;

import java.util.List;
import java.util.UUID;

/**
 * Connected moderator.
 *
 * <p>A moderator on duty uses the moderation mode: he receives special items, and may be invisible.
 */
public interface SnkPlayerModerator {
    /**
     * Load the moderator.
     *
     * @param name real name of the player
     * @param uuid real unique id of the player
     */
    void initModerator(String name, UUID uuid);

    /** {@return if the moderator watches a player} */
    boolean hasCible();

    /** {@return the name of the watched player, or {@code none}} */
    String getCible();

    /** {@return the state of the moderator as JSON, or null if it is not available} */
    String toJson();

    /** {@return the name of the moderator} */
    String getName();

    /** {@return if the moderator is invisible} */
    boolean isVanish();

    /**
     * Make the moderator visible or invisible.
     *
     * @param value true to be invisible
     */
    void setVanish(boolean value);
    /**
     * Enable or disable the moderation mode.
     *
     * @param value true to enable it
     */
    void setMod(boolean value);

    /**
     * Choose the player to watch.
     *
     * @param value name of the player, or {@code none}
     */
    void setCible(String value);

    /** {@return the last actions of the moderator, or null if the logs are not available} */
    List<ModLogs> getLastLogs();

    /** Save the state of the moderator and remove it from Redis. */
    void disconnectModerator();

    /** {@return if the moderation mode is enabled} */
    boolean isModeratorMod();

    /** {@return if the moderator is connected} */
    boolean isConnected();

    /** {@return the player} */
    SnkPlayer getSnkPlayer();

    /** {@return This function return the MemberId of the moderator} */
    @Deprecated long getMemberId();

    /** {@return This function return the current UUID of the moderator} */
    UUID getUUID();
}
