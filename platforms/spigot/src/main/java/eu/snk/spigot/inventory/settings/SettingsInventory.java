/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.inventory.settings;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SettingsGroup;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.ui.CustomGUI;
import eu.snk.api.ui.inventory.InteractInventory;
import eu.snk.api.utils.CustomItemStack;
import org.bukkit.Material;
import org.bukkit.Sound;

/** Menu where the player changes his settings. */
public class SettingsInventory extends CustomGUI {
    /** Create the menu. */
    public SettingsInventory() {
        super(4, Lang.get("settings.title"));
    }

    @Override
    protected void buildGui(SnkPlayer snkPlayer, InteractInventory inventory) {
        CustomItemStack pane = new CustomItemStack(Material.GRAY_STAINED_GLASS_PANE);

        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, pane);
        }

        for (SettingsIcon settingsIcon : SettingsIcon.values()) {
            inventory.setItem(settingsIcon.getSlot(), settingsIcon.getCustomItemStack());

            if (settingsIcon.isBoolean()) {
                boolean value = Boolean.parseBoolean(snkPlayer.getSetting(settingsIcon.getSettings()).toString());

                inventory.setItem(settingsIcon.getSlot() + 9,
                        new CustomItemStack((value ? Material.LIME_DYE : Material.GRAY_DYE))
                                .setName(Lang.get(
                                        "settings.toggle", "action", value ? Lang.get("settings.disable") : Lang.get("settings.enable")))
                                .setAction(player -> {
                                    snkPlayer.setSetting(settingsIcon.getSettings(), !value);

                                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);
                                    new SettingsInventory().openGui(player);
                                }));
            } else {
                try {
                    SettingsGroup settingsGroup = SettingsGroup.valueOf(snkPlayer.getSetting(settingsIcon.getSettings()).toString());
                    SettingsGroup next = next(settingsGroup);

                    inventory.setItem(settingsIcon.getSlot() + 9,
                            new CustomItemStack((settingsGroup == SettingsGroup.ALL                        ? Material.LIME_DYE
                                                                : (settingsGroup == SettingsGroup.FRIENDS) ? Material.PINK_DYE
                                                                                                           : Material.GRAY_DYE))
                                    .setName(Lang.get("settings.allow", "group",
                                            next == SettingsGroup.ALL                 ? Lang.get("settings.everyone")
                                                    : (next == SettingsGroup.FRIENDS) ? Lang.get("settings.friends-only")
                                                                                      : Lang.get("settings.nobody")))
                                    .setAction(player -> {
                                        snkPlayer.setSetting(settingsIcon.getSettings(), next);

                                        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);
                                        new SettingsInventory().openGui(player);
                                    }));

                } catch (IllegalArgumentException ignore) {}
            }
        }
    }

    /**
     * Find the next choice when the player clicks.
     *
     * @param settingsGroup current choice
     * @return the next choice, or the first one after the last
     */
    public static SettingsGroup next(SettingsGroup settingsGroup) {
        SettingsGroup[] vals = SettingsGroup.values();

        return vals[(settingsGroup.ordinal() + 1) % vals.length];
    }
}
