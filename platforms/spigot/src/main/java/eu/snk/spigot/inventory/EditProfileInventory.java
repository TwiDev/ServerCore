/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.inventory;

import de.rapha149.signgui.SignGUI;
import de.rapha149.signgui.SignGUIAction;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.common.players.NetworkPlayer;
import eu.snk.common.players.ProfileData;
import eu.snk.spigot.CoreSpigot;
import org.bukkit.Material;

import java.util.Collections;
import java.util.UUID;

/** Menu where the player renames his game profiles. */
public class EditProfileInventory extends ProfileGUI {
    /** Create the menu. */
    public EditProfileInventory() {
        super(Lang.get("profile.edit.title"));
    }

    @Override
    protected void constructGui(SnkPlayer snkPlayer, ProfileInteractInventory interactInventory) {
        int index = 0;

        NetworkPlayer networkPlayer = (NetworkPlayer) snkPlayer;

        ProfileData profileData = networkPlayer.getProfiles();

        for (ProfileData.Profile profile : profileData.getProfiles()) {
            if (index >= PROFILE_SLOTS.length) break;
            if (profile.getName().equals(ProfileData.MODERATOR_PROFILE)) continue;
            interactInventory.setItem(PROFILE_SLOTS[index],
                    new CustomItemStack(Material.PAPER)
                            .setName(Lang.get("profile.edit.profile.name", "profile", profile.getName()))
                            .setTexture(41)
                            .setLore(Lang.get("profile.edit.profile.description", "elapsed",
                                    ChooseProfileInventory.formatDuration(profile.getLastSeen()), "id", profile.getUuid().toString()))
                            .setAction((player, clickType) -> {
                                SignGUI.builder()
                                        .setLines(null, "^^^^^^^^^^", Lang.get("sign.new-name-1"), Lang.get("sign.new-name-2"))
                                        .setType(Material.OAK_SIGN)
                                        .setHandler((p, result) -> {
                                            String line = result.getLine(0);

                                            if (line != null && line.length() >= 4) {
                                                renameProfile(networkPlayer, profile.getUuid(), line.replace("&", "§"));
                                            } else {
                                                player.sendMessage(Lang.get("profile.edit.name-too-short"));
                                            }

                                            return Collections.singletonList(SignGUIAction.runSync(CoreSpigot.getInstance(), () -> {
                                                if (!player.isOnline()) return;

                                                interactInventory.setCheckClose(false);
                                                new ChooseProfileInventory().openGui(player);
                                            }));
                                        })
                                        .build()
                                        .open(player);
                            }));

            index++;
        }

        addBackButton(interactInventory);
    }

    private static void renameProfile(NetworkPlayer networkPlayer, UUID profileUUID, String name) {
        ProfileData profileData = networkPlayer.getProfiles();

        for (ProfileData.Profile profile : profileData.getProfiles()) {
            if (profile.getUuid().equals(profileUUID)) profile.setName(name);
        }

        networkPlayer.saveProfiles(profileData);
    }
}
