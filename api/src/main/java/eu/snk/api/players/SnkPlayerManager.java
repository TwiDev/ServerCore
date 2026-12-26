/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players;

import ch.twidev.swiftlogin.api.SwiftLogin;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Finds and loads the players of the network. */
public interface SnkPlayerManager {
    /**
     * Find a connected player.
     *
     * @param name name of the player
     * @return the player, or null if he is not connected
     */
    SnkPlayer getPlayer(String name);

    /**
     * Find a connected player.
     *
     * @param uuid unique id of the player
     * @return the player, or null if he is not connected
     */
    SnkPlayer getPlayer(UUID uuid);

    /**
     * Find a connected player by his former numeric id.
     *
     * @param id former id
     * @return the player, or null
     */
    SnkPlayer getPlayer(long id);

    /**
     * Find a player, connected or not.
     *
     * @param name name of the player
     * @return the player. {@link SnkOfflinePlayer#isExists()} tells if he has already joined the network
     */
    SnkOfflinePlayer getOfflinePlayer(String name);

    /**
     * Find a player, connected or not.
     *
     * @param uuid unique id of the player
     * @return the player. {@link SnkOfflinePlayer#isExists()} tells if he has already joined the network
     */
    SnkOfflinePlayer getOfflinePlayer(UUID uuid);

    /**
     * Find the owner of a game profile.
     *
     * @param profileId id of the game profile
     * @return the player, or null
     */
    SnkOfflinePlayer getPlayerByProfile(UUID profileId);

    /**
     * Load a player when he joins the network.
     *
     * @param swiftLogin plugin which checked the identity of the player
     * @param name name of the player
     * @param uuid unique id of the player
     * @return the loaded player
     */
    SnkPlayer initPlayer(SwiftLogin<?> swiftLogin, String name, UUID uuid);

    /**
     * Check if a player is connected to the network.
     *
     * @param name name of the player
     * @return if his data is loaded
     */
    boolean isLoadedPlayer(String name);

    /**
     * Check if a player is connected to the network.
     *
     * @param uuid unique id of the player
     * @return if his data is loaded
     */
    boolean isLoadedPlayer(UUID uuid);

    /**
     * Read the name of a player on another thread.
     *
     * @param uuid unique id of the player
     * @return the future name, null if the player is unknown
     */
    CompletableFuture<String> getAsyncPlayerOriginName(UUID uuid);
    /**
     * Read the name of a player.
     *
     * @param uuid unique id of the player
     * @return the name, or null if the player is unknown
     */
    String getPlayerOriginName(UUID uuid);

    /**
     * Find the game profile currently used by a player.
     *
     * @param uuid unique id of the player
     * @return the id of the profile, or null
     */
    UUID getCurrentProfile(UUID uuid);

    /**
     * Find the game profile currently used by a player.
     *
     * @param uuid unique id of the player, as text
     * @return the id of the profile, or null
     */
    UUID getCurrentProfile(String uuid);
}
