/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.squad;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Finds, creates and lists the squads. */
public interface SquadManager {
    /**
     * Find the squad of a connected player.
     *
     * @param player name of the player
     * @return the squad, or null
     */
    Squad getSquadByPlayer(String player);

    /**
     * Check if a connected player is in a squad.
     *
     * @param player name of the player
     * @return if the player has a squad
     */
    boolean hasSquad(String player);

    /**
     * Load a squad.
     *
     * @param name name of the squad
     * @return the squad
     */
    Squad getSquad(String name);

    /**
     * Load a squad.
     *
     * @param id identifier of the squad
     * @return the squad
     */
    Squad getSquad(long id);

    /**
     * Find the squad created by a player.
     *
     * @param name name of the player
     * @return the squad, or null
     */
    @Deprecated Squad getSquadByAuthor(String name);

    /**
     * Check if a squad is loaded in Redis.
     *
     * @param name name of the squad
     * @return if the squad is loaded
     */
    boolean exists(String name);

    /**
     * Check if a squad is loaded in Redis.
     *
     * @param id identifier of the squad
     * @return if the squad is loaded
     */
    boolean exists(long id);

    /**
     * Create a squad.
     *
     * @param name name of the squad
     * @param author unique id of the player who will lead it
     */
    void createScad(String name, UUID author);

    /**
     * Read a page of the list of the squads, on another thread.
     *
     * @param min position of the first squad
     * @param max position after the last squad
     * @param squadComparator order of the list
     * @return the future page
     */
    CompletableFuture<List<SquadInfo>> getAsyncSquads(int min, int max, SquadComparator squadComparator);

    /**
     * Check if a name is already used, even by a squad which is not loaded.
     *
     * @param name name to check
     * @return if a squad has this name
     */
    boolean isCreated(String name);
}
