/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.servers;

import java.util.UUID;

/** Message sent to the network when a player joins or leaves a server. */
public class SnkServerPlayer {
    private PlayerUpdateType playerUpdateType;
    private String serverName;
    private long serverId;

    private String playerName;
    private UUID playerUUID;

    private int currentCount;

    /**
     * Create the message.
     *
     * @param playerUpdateType if the player joins or leaves
     * @param serverName name of the server
     * @param serverId identifier of the server
     * @param playerName name of the player, or null
     * @param playerUUID unique id of the player
     * @param currentCount number of players after the change
     */
    public SnkServerPlayer(
            PlayerUpdateType playerUpdateType, String serverName, long serverId, String playerName, UUID playerUUID, int currentCount) {
        this.playerUpdateType = playerUpdateType;
        this.serverName = serverName;
        this.serverId = serverId;
        this.playerName = playerName;
        this.playerUUID = playerUUID;
        this.currentCount = currentCount;
    }

    /** {@return if the player joins or leaves} */
    public PlayerUpdateType getPlayerUpdateType() {
        return playerUpdateType;
    }

    /**
     * Change the type of the message.
     *
     * @param playerUpdateType if the player joins or leaves
     */
    public void setPlayerUpdateType(PlayerUpdateType playerUpdateType) {
        this.playerUpdateType = playerUpdateType;
    }

    /** {@return the name of the server} */
    public String getServerName() {
        return serverName;
    }

    /**
     * Change the server.
     *
     * @param serverName name of the server
     */
    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

    /** {@return the identifier of the server} */
    public long getServerId() {
        return serverId;
    }

    /**
     * Change the server.
     *
     * @param serverId identifier of the server
     */
    public void setServerId(long serverId) {
        this.serverId = serverId;
    }

    /** {@return the name of the player, or null when he leaves} */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Change the player.
     *
     * @param playerName name of the player
     */
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    /** {@return the unique id of the player} */
    public UUID getPlayerUUID() {
        return playerUUID;
    }

    /**
     * Change the player.
     *
     * @param playerUUID unique id of the player
     */
    public void setPlayerUUID(UUID playerUUID) {
        this.playerUUID = playerUUID;
    }

    /** {@return the number of players after the change} */
    public int getCurrentCount() {
        return currentCount;
    }

    /**
     * Change the number of players.
     *
     * @param currentCount new number
     */
    public void setCurrentCount(int currentCount) {
        this.currentCount = currentCount;
    }

    /** What the player does. */
    public enum PlayerUpdateType {

        /** He leaves the server. */
        REMOVE,
        /** He joins the server. */
        ADD

    }
}
