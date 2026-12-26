/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.servers;

/** Message sent to the network when a server changes, or to ask for a change. */
public class UpdatedServerStatus {
    private String serverName;

    private long serverId;

    private StatusType statusType;

    /**
     * Create the message.
     *
     * @param serverName name of the server
     * @param serverId identifier of the server, -1 if it does not exist yet
     * @param statusType what happens
     */
    public UpdatedServerStatus(String serverName, long serverId, StatusType statusType) {
        this.serverName = serverName;
        this.serverId = serverId;
        this.statusType = statusType;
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

    /** {@return what happens} */
    public StatusType getStatusType() {
        return statusType;
    }

    /**
     * Change the type of the message.
     *
     * @param statusType what happens
     */
    public void setStatusType(StatusType statusType) {
        this.statusType = statusType;
    }

    /** What happens to the server. */
    public enum StatusType {

        /** It has started. */
        REGISTER,
        /** It has stopped. */
        DESTROY,
        /** It opens or closes to the players. Not used yet. */
        MAINTENANCE,
        /** Ask the proxy to stop it. */
        SHUTDOWN,
        /** Not used yet. */
        RESCUED,
        /** Ask the proxy to start a new one. */
        CREATE
    }
}
