/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.inventory;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.api.utils.Title;
import eu.snk.common.players.NetworkPlayer;
import eu.snk.common.players.ProfileData;
import org.bukkit.Material;
import org.bukkit.Sound;

/** Asks the player to confirm the deletion of a game profile. */
public class DeleteProfileConfirmation extends ProfileGUI {
    private final ProfileData.Profile profile;

    /**
     * Create the menu.
     *
     * @param profile profile to delete
     */
    public DeleteProfileConfirmation(ProfileData.Profile profile) {
        super(Lang.get("profile.delete.title"));

        this.profile = profile;
    }

    @Override
    protected void constructGui(SnkPlayer snkPlayer, ProfileInteractInventory interactInventory) {
        // 11 13 15

        interactInventory.setParent(this);
        if (profile == null) return;

        NetworkPlayer networkPlayer = (NetworkPlayer) snkPlayer;

        interactInventory.setItem(10,
                new CustomItemStack(Material.PAPER)
                        .setName(Lang.get("profile.delete.confirm.name"))
                        .setLore(Lang.get("profile.delete.confirm.description"))
                        .setTexture(9)
                        .setAction(player -> {
                            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1, 1);
                            networkPlayer.deleteProfile(profile.getUuid());
                            Title.sendTitle(player, null, Lang.get("profile.delete.loading"), 5, 40, 5);
                            interactInventory.setCheckClose(false);
                            new ChooseProfileInventory().openGui(player);
                        }));

        interactInventory.setItem(12,
                new CustomItemStack(Material.PAPER)
                        .setName(Lang.get("profile.delete.profile", "profile", profile.getName()))
                        .setTexture(42));

        interactInventory.setItem(14,
                new CustomItemStack(Material.PAPER)
                        .setName(Lang.get("profile.delete.cancel.name"))
                        .setLore(Lang.get("profile.delete.cancel.description"))
                        .setTexture(10)
                        .setAction(player -> {
                            switchTo(new ChooseProfileInventory(), player, interactInventory, Sound.ENTITY_VILLAGER_NO);
                        }));

        addBackButton(interactInventory);
    }

    /** {@return the profile to delete} */
    public ProfileData.Profile getProfile() {
        return profile;
    }
}
