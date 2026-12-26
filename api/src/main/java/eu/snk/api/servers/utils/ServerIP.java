/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.servers.utils;

import java.util.Objects;

/** Address of a server. */
public class ServerIP {
    private final String ip;
    private final Integer port;

    /**
     * Create an address.
     *
     * @param ip IP address or host name
     * @param port port
     */
    public ServerIP(String ip, Integer port) {
        this.ip = ip;
        this.port = port;
    }

    /** {@return the IP address or host name} */
    public String getIp() {
        return this.ip;
    }

    /** {@return the port} */
    public Integer getPort() {
        return this.port;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ServerIP)) return false;

        ServerIP serverIP = (ServerIP) other;
        return Objects.equals(ip, serverIP.ip) && Objects.equals(port, serverIP.port);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ip, port);
    }

    @Override
    public String toString() {
        return this.ip + ":" + this.port;
    }
}
