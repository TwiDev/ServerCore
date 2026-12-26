/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.platform;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Softwares which can run the API. */
@Getter
@AllArgsConstructor
public enum PlatformType {
    /** Game server. */
    SPIGOT("Spigot"),
    /** Proxy between the players and the game servers. */
    BUNGEE("Bungeecord"),
    /** Bedrock server. Not used. */
    @Deprecated BEDROCK("Bedrock");

    /** Name of the software. */
    private final String platformName;
}
