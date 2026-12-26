/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players;

/** Settings that a player can change in the menu. Each one has a value for the new players. */
public enum SnkPlayerSettings {
    /** Warn the player when the resource pack is not loaded. */
    PACK_WARNING(true),
    /** Who can send private messages to the player. */
    ALLOW_DM(SettingsGroup.ALL),
    /** Receive friend requests. */
    ALLOW_FRIENDS_REQUESTS(true),
    /** Who can invite the player into a group. */
    ALLOW_PARTY_INVITES(SettingsGroup.ALL),
    /** Who can invite the player into a squad. */
    ALLOW_SQUAD_INVITES(SettingsGroup.ALL),
    /** Be notified when a friend joins the network. */
    ALLOW_FRIEND_ALERTS(true),
    /** Go straight to a game server when joining the network. */
    AUTO_PLAY(false),
    /** Play the sounds of the equipment. */
    EQUIPMENT_SOUND(false);

    private final Object defaultValue;

    SnkPlayerSettings(Object defaultValue) {
        this.defaultValue = defaultValue;
    }

    /** {@return the value for the new players} */
    public Object getDefaultValue() {
        return defaultValue;
    }
}
