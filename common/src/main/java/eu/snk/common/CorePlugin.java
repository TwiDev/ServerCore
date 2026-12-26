/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common;

import eu.snk.api.SnkAPI;
import eu.snk.api.platform.PlatformType;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.servers.utils.ServerIP;

import java.util.logging.Logger;

/** What a platform must provide to run {@link CoreAPI}. */
public interface CorePlugin {
    /** {@return the Bukkit or BungeeCord plugin} */
    Object getPlugin();

    /** {@return the platform} */
    PlatformType getPlatformType();

    /** {@return the name of this server on the network} */
    String getServerName();

    /** {@return the address of this server} */
    ServerIP getServerIP();

    /** {@return the kind of server} */
    SnkServerType getServerType();

    /** {@return the maximum number of players} */
    default int getServerLimit() {
        return 100;
    }

    /** {@return if the data of the players must stay in Redis when they leave} */
    default boolean cancelPlayerDisconnection() {
        return false;
    }

    /** Register this server on the network. */
    default void initServer() {
        if (SnkAPI.get() == null) throw new NullPointerException("Snk API is not defined");

        SnkServer server = SnkAPI.get().getServerManager().initServer(
                this.getServerName(), this.getServerIP(), this.getServerType(), this.getServerLimit());

        this.log("Init server " + server.getServerName() + " successfully | " + server.getServerIP().getIp() + ":"
                + server.getServerIP().getPort());
    }

    /**
     * Write a message in the console.
     *
     * @param message text to write
     */
    default void log(String message) {
        Logger.getLogger("SNK-CORE").info(message);
    }
}
