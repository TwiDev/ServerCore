/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.inventory.settings;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayerSettings;
import eu.snk.api.utils.CustomItemStack;
import org.bukkit.Material;

/** Icons of the menu of the settings. */
public enum SettingsIcon {
    /** Friend requests. */
    FRIENDS_REQUESTS(SnkPlayerSettings.ALLOW_FRIENDS_REQUESTS, true, Material.PAPER, 10, Lang.get("settings.friends-requests.name"),
            Lang.get("settings.friends-requests.description")),
    /** Private messages. */
    ALLOW_DM(SnkPlayerSettings.ALLOW_DM, false, Material.NAME_TAG, 11, Lang.get("settings.allow-dm.name"),
            Lang.get("settings.allow-dm.description")),
    /** Invitations into a group. */
    PARTY_INVITES(SnkPlayerSettings.ALLOW_PARTY_INVITES, false, Material.ANVIL, 12, Lang.get("settings.party-invites.name"),
            Lang.get("settings.party-invites.description")),
    /** Invitations into a squad. */
    SQUAD_INVITES(SnkPlayerSettings.ALLOW_SQUAD_INVITES, false, Material.BOOK, 13, Lang.get("settings.squad-invites.name"),
            Lang.get("settings.squad-invites.description")),
    /** Warnings about the resource pack. */
    PACK_WARNING(SnkPlayerSettings.PACK_WARNING, true, Material.ITEM_FRAME, 14, Lang.get("settings.pack-warning.name"),
            Lang.get("settings.pack-warning.description")),
    /** Connection of the friends. */
    FRIEND_ALERTS(SnkPlayerSettings.ALLOW_FRIEND_ALERTS, true, Material.BELL, 15, Lang.get("settings.friend-alerts.name"),
            Lang.get("settings.friend-alerts.description")),
    /** Direct access to the game. */
    AUTO_JOIN(SnkPlayerSettings.AUTO_PLAY, true, Material.COMMAND_BLOCK, 16, Lang.get("settings.auto-join.name"),
            Lang.get("settings.auto-join.description"));

    private final SnkPlayerSettings settings;
    private final boolean isBoolean;
    private final Material icon;
    private final String displayName, lore;
    private final int slot;

    private final CustomItemStack customItemStack;

    SettingsIcon(SnkPlayerSettings settings, boolean isBoolean, Material icon, int slot, String displayName, String lore) {
        this.settings = settings;
        this.isBoolean = isBoolean;
        this.icon = icon;
        this.slot = slot;
        this.displayName = displayName;
        this.lore = lore;

        this.customItemStack = new CustomItemStack(icon).setName(displayName).setLore(lore);
    }

    /** {@return if the setting is on or off, false if it is a {@link eu.snk.api.players.SettingsGroup}} */
    public boolean isBoolean() {
        return isBoolean;
    }

    /** {@return the item displayed in the menu} */
    public CustomItemStack getCustomItemStack() {
        return customItemStack;
    }

    /** {@return the place of the item} */
    public int getSlot() {
        return slot;
    }

    /** {@return the changed setting} */
    public SnkPlayerSettings getSettings() {
        return settings;
    }

    /** {@return the material of the item} */
    public Material getIcon() {
        return icon;
    }

    /** {@return the name of the setting} */
    public String getDisplayName() {
        return displayName;
    }

    /** {@return the description of the setting} */
    public String getLore() {
        return lore;
    }
}
