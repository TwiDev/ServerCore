/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.utils;

import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.LinkedHashMap;
import java.util.Map;

/** Versions of Minecraft and their number in the network protocol. */
public enum ProtocolVersion {
    /** Minecraft 1.20.2. */
    MINECRAFT_1_20_2(764),
    /** Minecraft 1.20.1. */
    MINECRAFT_1_20_1(763),
    /** Minecraft 1.20. */
    MINECRAFT_1_20(763),
    /** Minecraft 1.19.4. */
    MINECRAFT_1_19_4(762),
    /** Minecraft 1.19.3. */
    MINECRAFT_1_19_3(761),
    /** Minecraft 1.19.2. */
    MINECRAFT_1_19_2(760),
    /** Minecraft 1.19.1. */
    MINECRAFT_1_19_1(760),
    /** Minecraft 1.19. */
    MINECRAFT_1_19(759),
    /** Minecraft 1.18.2. */
    MINECRAFT_1_18_2(758),
    /** Minecraft 1.18.1. */
    MINECRAFT_1_18_1(757),
    /** Minecraft 1.18. */
    MINECRAFT_1_18(757),
    /** Minecraft 1.17.1. */
    MINECRAFT_1_17_1(756),
    /** Minecraft 1.17. */
    MINECRAFT_1_17(755),
    /** Minecraft 1.16.5. */
    MINECRAFT_1_16_5(754),
    /** Minecraft 1.16.4. */
    MINECRAFT_1_16_4(754),
    /** Minecraft 1.16.3. */
    MINECRAFT_1_16_3(753),
    /** Minecraft 1.16.2. */
    MINECRAFT_1_16_2(751),
    /** Minecraft 1.16.1. */
    MINECRAFT_1_16_1(736),
    /** Minecraft 1.16. */
    MINECRAFT_1_16(735),
    /** Minecraft 1.15.2. */
    MINECRAFT_1_15_2(578),
    /** Minecraft 1.15.1. */
    MINECRAFT_1_15_1(575),
    /** Minecraft 1.15. */
    MINECRAFT_1_15(573),
    /** Minecraft 1.14.4. */
    MINECRAFT_1_14_4(498),
    /** Minecraft 1.14.3. */
    MINECRAFT_1_14_3(490),
    /** Minecraft 1.14.2. */
    MINECRAFT_1_14_2(485),
    /** Minecraft 1.14.1. */
    MINECRAFT_1_14_1(480),
    /** Minecraft 1.14. */
    MINECRAFT_1_14(477),
    /** Minecraft 1.13.2. */
    MINECRAFT_1_13_2(404),
    /** Minecraft 1.13.1. */
    MINECRAFT_1_13_1(401),
    /** Minecraft 1.13. */
    MINECRAFT_1_13(393),
    /** Minecraft 1.12.2. */
    MINECRAFT_1_12_2(340),
    /** Minecraft 1.12.1. */
    MINECRAFT_1_12_1(338),
    /** Minecraft 1.12. */
    MINECRAFT_1_12(335),
    /** Minecraft 1.11.2. */
    MINECRAFT_1_11_2(316),
    /** Minecraft 1.11.1. */
    MINECRAFT_1_11_1(316),
    /** Minecraft 1.11. */
    MINECRAFT_1_11(315),
    /** Minecraft 1.10. */
    MINECRAFT_1_10(210),
    /** Minecraft 1.9.4. */
    MINECRAFT_1_9_4(110),
    /** Minecraft 1.9.2. */
    MINECRAFT_1_9_2(109),
    /** Minecraft 1.9.1. */
    MINECRAFT_1_9_1(108),
    /** Minecraft 1.9. */
    MINECRAFT_1_9(107),
    /** Minecraft 1.8. */
    MINECRAFT_1_8(47),
    /** Minecraft 1.7.6. */
    MINECRAFT_1_7_6(5),
    /** Minecraft 1.7.2. */
    MINECRAFT_1_7_2(4),
    /** Unknown version. */
    UNKNOWN(0);

    private final int number;
    private static final Map<Integer, ProtocolVersion> numbers;

    static {
        numbers = new LinkedHashMap<>();
        for (ProtocolVersion version : values()) {
            numbers.put(version.number, version);
        }
    }

    ProtocolVersion(int versionNumber) {
        this.number = versionNumber;
    }

    /**
     * Find a version.
     *
     * @param versionNumber number of the protocol
     * @return the version, or {@link #UNKNOWN}
     */
    public static ProtocolVersion getVersion(int versionNumber) {
        ProtocolVersion protocolVersion = numbers.get(versionNumber);
        if (protocolVersion != null) {
            return protocolVersion;
        }
        return UNKNOWN;
    }

    /**
     * Find a version, or the closest later one.
     *
     * @param versionNumber number of the protocol
     * @return the version
     */
    public static ProtocolVersion minimumVersion(int versionNumber) {
        ProtocolVersion protocolVersion = getVersion(versionNumber);
        if (protocolVersion == UNKNOWN) {
            for (ProtocolVersion version : values()) {
                if (version.toInt() >= versionNumber) {
                    return version;
                }
            }
        }
        return protocolVersion;
    }

    /**
     * Find a version, or the closest earlier one.
     *
     * @param versionNumber number of the protocol
     * @return the version
     */
    public static ProtocolVersion matchVersion(int versionNumber) {
        ProtocolVersion protocolVersion = getVersion(versionNumber);
        if (protocolVersion == UNKNOWN) {
            for (ProtocolVersion version : values()) {
                if (version.toInt() <= versionNumber) {
                    return version;
                }
            }
        }
        return protocolVersion;
    }

    /**
     * Get the version used by a player connected to this proxy.
     *
     * @param player player to read
     * @return his version
     */
    public static ProtocolVersion of(ProxiedPlayer player) {
        return minimumVersion(player.getPendingConnection().getVersion());
    }

    /** {@return the number of the protocol} */
    public int toInt() {
        return number;
    }

    @Override
    public String toString() {
        return name().replace("MINECRAFT_", "").replace("_", ".");
    }
}
