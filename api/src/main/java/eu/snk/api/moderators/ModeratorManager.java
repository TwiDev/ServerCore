/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.moderators;

import eu.snk.api.messages.TextComponentBuilder;
import eu.snk.api.players.SnkPlayer;

import java.util.Collection;
import java.util.UUID;

/** Finds the moderators, and sends them messages. */
public interface ModeratorManager {
    /**
     * Load the state of a moderator when he joins the network.
     *
     * @param snkPlayer connected player
     * @return the moderator, or null if the player is not one
     */
    SnkPlayerModerator loadModerator(SnkPlayer snkPlayer);

    /**
     * Find a connected moderator.
     *
     * @param name name of the player
     * @return the moderator, or null
     */
    SnkPlayerModerator getModerator(String name);

    /**
     * Find a connected moderator.
     *
     * @param snkPlayer connected player, or null
     * @return the moderator, or null
     */
    SnkPlayerModerator getModerator(SnkPlayer snkPlayer);

    /**
     * Find a connected moderator by his former numeric id.
     *
     * @param id former id
     * @return the moderator, or null
     */
    SnkPlayerModerator getModerator(long id);

    /**
     * Find a connected moderator.
     *
     * @param uuid unique id of the player
     * @return the moderator, or null
     */
    SnkPlayerModerator getModerator(UUID uuid);

    /** {@return the former numeric ids of the connected moderators, or null} */
    Collection<Long> getLoadedModerator();

    /**
     * Send a message to the moderators connected to this server.
     *
     * @param tcb message to send
     */
    void sendToModerators(TextComponentBuilder tcb);

    /**
     * Write an action in the logs.
     *
     * @param moderator moderator who did the action
     * @param action type of action
     * @param reason reason given by the moderator
     * @return the log, or null if the logs are not available
     */
    ModLogs generateModLogs(SnkPlayerModerator moderator, String action, String reason);

    /**
     * Check the rank of a player.
     *
     * @param player connected player
     * @return if he is a moderator
     */
    boolean isModerator(SnkPlayer player);

    /**
     * Check the rank of a player.
     *
     * @param uuid unique id of the player
     * @return if he is connected and a moderator
     */
    boolean isModerator(UUID uuid);

    /**
     * Check the rank of a player by his former numeric id.
     *
     * @param memberId former id
     * @return if he is connected and a moderator
     */
    boolean isModerator(long memberId);

    /**
     * Check the rank of a player.
     *
     * @param name name of the player
     * @return if he is connected and a moderator
     */
    boolean isModerator(String name);
}
