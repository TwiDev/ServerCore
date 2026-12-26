/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.inventory;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.common.players.NetworkPlayer;
import eu.snk.common.players.ProfileData;
import org.bukkit.EntityEffect;
import org.bukkit.Material;
import org.bukkit.Sound;

import java.util.List;

import static eu.snk.spigot.inventory.ChooseProfileInventory.formatDuration;

/** Menu of the deleted game profiles, where the premium players can recover them. */
public class DeletedProfileInventory extends ProfileGUI {
    /** Create the menu. */
    public DeletedProfileInventory() {
        super(Lang.get("profile.recover.title"));
    }

    @Override
    protected void constructGui(SnkPlayer snkPlayer, ProfileInteractInventory interactInventory) {
        int profileLimit = snkPlayer.getRank().getProfileSlots();
        int index = 0;
        int maxDeletedProfiles = snkPlayer.getRank().getPower() >= RankList.SUBSCRIBER.getPower() ? 12 : 6;

        NetworkPlayer networkPlayer = (NetworkPlayer) snkPlayer;

        ProfileData profileData = networkPlayer.getProfiles();

        int start = Math.max(profileData.getArchivedProfiles().size() - PROFILE_SLOTS.length, 0);
        List<ProfileData.Profile> lastNElements =
                profileData.getArchivedProfiles().subList(start, profileData.getArchivedProfiles().size());
        for (int i = lastNElements.size() - 1; i >= 0; i--) {
            ProfileData.Profile profile = lastNElements.get(i);

            if (profile.getName().equals(ProfileData.MODERATOR_PROFILE)) continue;
            if (index >= PROFILE_SLOTS.length || index >= maxDeletedProfiles) break;

            interactInventory.setItem(PROFILE_SLOTS[index],
                    new CustomItemStack(Material.PAPER)
                            .setName(Lang.get("profile.recover.profile.name", "profile", profile.getName()))
                            .setTexture(42)
                            .setLore(Lang.get("profile.recover.profile.description", "elapsed", formatDuration(profile.getLastSeen()), "id",
                                    profile.getUuid().toString()))
                            .setAction((player, clickType) -> {
                                if (networkPlayer.getRank().getPower() < RankList.PREMIUM.getPower()) {
                                    player.sendMessage(Lang.get("profile.recover.premium-only"));

                                    player.playEffect(EntityEffect.BREAK_EQUIPMENT_HELMET);
                                    player.closeInventory();
                                    return;
                                }

                                ProfileData currentData = networkPlayer.getProfiles();

                                if (currentData.getProfiles().size() >= profileLimit) {
                                    player.sendMessage(Lang.get("profile.recover.too-many"));
                                    return;
                                }

                                // Profiles are compared by uuid: this is another copy of the data
                                boolean archived = currentData.getArchivedProfiles().removeIf(p -> p.getUuid().equals(profile.getUuid()));
                                if (!archived) return;

                                currentData.getProfiles().add(profile);
                                networkPlayer.saveProfiles(currentData);
                                switchTo(new ChooseProfileInventory(), player, interactInventory, Sound.BLOCK_ANVIL_USE);
                            }));

            index++;
        }

        addBackButton(interactInventory);
    }
}
