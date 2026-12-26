/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.limbo;

/** Server found for a waiting player. */
public class LimboServerSelected {
    private final String serverName;

    private final boolean premium;

    /**
     * Create the result.
     *
     * @param serverName name of the server
     * @param premium true if the place is reserved for the premium players
     */
    public LimboServerSelected(String serverName, boolean premium) {
        this.serverName = serverName;
        this.premium = premium;
    }

    /** {@return the name of the server} */
    public String getServerName() {
        return serverName;
    }

    /** {@return if the place is reserved for the premium players} */
    public boolean isPremium() {
        return premium;
    }
}
