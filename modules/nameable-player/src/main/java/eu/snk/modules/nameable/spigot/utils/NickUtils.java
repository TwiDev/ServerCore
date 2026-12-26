/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.nameable.spigot.utils;

import com.mojang.authlib.properties.Property;

import java.util.UUID;

/** Reads the skins of the premium players. */
public final class NickUtils {
    private NickUtils() {}

    /**
     * Get the texture and the signature of the skin of a premium player.
     *
     * @param player unique id of the premium player
     * @return the texture, then the signature
     */
    public static String[] cloneSkin(UUID player) {
        Property skin = SkinUtils.getOriginalSkin(player);

        return skin != null ? new String[] {skin.getValue(), skin.getSignature()} : new String[] {null, null};
    }
}
