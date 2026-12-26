/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.servers;

import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.servers.utils.ServerIP;

import java.util.Collection;
import java.util.UUID;

/**
 * Running server of the network.
 *
 * <p>Its state is in Redis: every server sees the same number of players, and is told when something changes.
 */
public interface SnkServer {
    /**
     * Register the server on the network.
     *
     * @param server address of the server
     */
    void initServer(ServerIP server);

    /** {@return the maximum number of players} */
    int getMaxPlayers();

    /**
     * Change the maximum number of players.
     *
     * @param players new maximum
     */
    void setMaxPlayers(int players);

    /**
     * Close or open the server to the players.
     *
     * @param value true to close it
     */
    void changeMaintenance(boolean value);

    /** {@return the name of the server} */
    String getServerName();

    /** {@return the connected players. Their data is loaded one by one: use {@link #getPlayerUUIDList()} if possible} */
    @Deprecated Collection<SnkPlayer> getPlayerList();

    /** {@return the unique ids of the connected players} */
    Collection<String> getPlayerUUIDList();

    /** {@return the number of connected players} */
    int countOnlinePlayers();

    /** {@return the number of connected members of the staff} */
    default int countPoweredPlayers() {
        return countPoweredPlayers(RankList.GUIDE.getPower());
    }

    /**
     * Count the players from a rank.
     *
     * @param power minimum power
     * @return the number of connected players with at least this power
     */
    int countPoweredPlayers(int power);

    /** {@return the date of the last answer of the server, always 0} */
    long getLastPing();

    /**
     * Read an answer of the server. Not available.
     *
     * @param value number of the answer
     * @return the answer, or null
     */
    Object getServerResponseMessage(int value);

    /** {@return if the server is closed to the players} */
    boolean isInMaintenance();

    /** {@return if the server is open to the players} */
    boolean isOnline();

    /** {@return the address of the server} */
    ServerIP getServerIP();

    /** {@return the power needed to join the server, 0 for everyone} */
    int getPowerAccess();

    /**
     * Change the power needed to join the server.
     *
     * @param value new power, 0 for everyone
     */
    void setPowerAccess(int value);

    /** Remove the server from the network. */
    void shutdown();

    /** {@return the state of the server} */
    SnkServerStatus getServerStatus();

    /** {@return the kind of server} */
    SnkServerType getServerType();

    /** {@return the identifier of the server} */
    long getServerId();

    /**
     * Add a player to the server, and tell the network.
     *
     * @param snkPlayer player who has joined
     */
    void setPlayerInServer(SnkPlayer snkPlayer);

    /**
     * Remove a player from the server, and tell the network.
     *
     * @param uuid unique id of the player who has left
     */
    void removePlayerInServer(UUID uuid);
}
