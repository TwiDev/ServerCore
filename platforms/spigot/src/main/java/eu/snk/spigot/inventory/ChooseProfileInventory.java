/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.inventory;

import eu.snk.api.events.PlayerLoadProfileEvent;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.api.utils.TimerUtils;
import eu.snk.api.utils.Title;
import eu.snk.common.players.NetworkPlayer;
import eu.snk.common.players.ProfileData;
import eu.snk.spigot.CoreSpigot;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.entity.Player;

/**
 * Menu opened when a player joins a game server: he chooses, creates or deletes a game profile.
 */
public class ChooseProfileInventory extends ProfileGUI {
    /** Create the menu. */
    public ChooseProfileInventory() {
        super(Lang.get("profile.choose.title"));
    }

    @Override
    protected void constructGui(SnkPlayer snkPlayer, ProfileInteractInventory interactInventory) {
        NetworkPlayer networkPlayer = (NetworkPlayer) snkPlayer;
        int index = 0;

        for (ProfileData.Profile profile : networkPlayer.getProfiles().getProfiles()) {
            if (profile.getName().equals(ProfileData.MODERATOR_PROFILE)) continue;
            if (index >= PROFILE_SLOTS.length) break;

            interactInventory.setItem(PROFILE_SLOTS[index], createProfileIcon(networkPlayer, profile, interactInventory));
            index++;
        }

        int profileLimit = snkPlayer.getRank().getProfileSlots();
        for (int i = index; i < PROFILE_SLOTS.length; i++) {
            CustomItemStack icon;
            if (i >= profileLimit) {
                icon = createLockedIcon();
            } else {
                icon = i == index ? createNewProfileIcon(networkPlayer, interactInventory) : createEmptyIcon();
            }

            interactInventory.setItem(PROFILE_SLOTS[i], icon);
        }

        this.addMenuItems(interactInventory);
    }

    private CustomItemStack createProfileIcon(
            NetworkPlayer networkPlayer, ProfileData.Profile profile, ProfileInteractInventory interactInventory) {
        String armyText = profile.getArmy() == null ? Lang.get("profile.choose.no-army") : profile.getArmy();
        String soldierLevel = profile.getJob() < 0 ? Lang.get("profile.choose.loading") : String.valueOf(profile.getJob());
        String playTime = TimerUtils.getTimeCooldown(Math.toIntExact(profile.getPlayTime()));

        return new CustomItemStack(Material.PAPER)
                .setName(Lang.get("profile.choose.profile.name", "profile", profile.getName()))
                .setTexture(41)
                .setLore(Lang.get("profile.choose.profile.description", "elapsed", formatDuration(profile.getLastSeen()), "army", armyText,
                        "level", soldierLevel, "playtime", playTime, "id", profile.getUuid().toString()))
                .setAction((player, clickType) -> {
                    if (clickType == ClickType.RIGHT) {
                        switchTo(new DeleteProfileConfirmation(profile), player, interactInventory, Sound.UI_BUTTON_CLICK);
                    } else {
                        loadProfile(player, networkPlayer, profile);
                    }
                });
    }

    /**
     * Use a profile. A title hides the screen while the inventory is loading.
     */
    private static void loadProfile(Player player, NetworkPlayer networkPlayer, ProfileData.Profile profile) {
        networkPlayer.loadProfile(indexOf(networkPlayer.getProfiles(), profile));

        Title.sendTitle(player, "☻", "", 10, 30, 20);

        Bukkit.getScheduler().runTask(
                CoreSpigot.getInstance(), () -> Bukkit.getPluginManager().callEvent(new PlayerLoadProfileEvent(networkPlayer)));

        Title.sendTitle(player, "☻", "", 0, 10, 20);

        player.closeInventory();
    }

    private static int indexOf(ProfileData profileData, ProfileData.Profile profile) {
        for (int i = 0; i < profileData.getProfiles().size(); i++) {
            if (profileData.getProfiles().get(i).getUuid().equals(profile.getUuid())) return i;
        }

        return -1;
    }

    private CustomItemStack createNewProfileIcon(NetworkPlayer networkPlayer, ProfileInteractInventory interactInventory) {
        return new CustomItemStack(Material.PAPER).setName(Lang.get("profile.choose.create")).setTexture(18).setAction(player -> {
            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1, 1);
            networkPlayer.createProfile();
            interactInventory.setCheckClose(false);
            new ChooseProfileInventory().openGui(player);
        });
    }

    private static CustomItemStack createEmptyIcon() {
        return new CustomItemStack(Material.PAPER).setName(Lang.get("profile.choose.empty-slot")).setTexture(40);
    }

    private static CustomItemStack createLockedIcon() {
        return new CustomItemStack(Material.PAPER)
                .setName(Lang.get("profile.choose.locked-slot.name"))
                .setLore(Lang.get("profile.choose.locked-slot.description"))
                .setTexture(10);
    }

    /**
     * Buttons around the profiles: edit, deleted profiles and disconnection.
     */
    private void addMenuItems(ProfileInteractInventory interactInventory) {
        interactInventory.setItem(44, new CustomItemStack(Material.MAP).setName("").setLore("").setTexture(3));
        interactInventory.setItem(17,
                new CustomItemStack(Material.NAME_TAG)
                        .setName(Lang.get("profile.choose.edit.name"))
                        .setLore(Lang.get("profile.choose.edit.description"))
                        .setAction(player -> switchTo(new EditProfileInventory(), player, interactInventory, Sound.UI_BUTTON_CLICK)));
        interactInventory.setItem(26,
                new CustomItemStack(Material.HOPPER)
                        .setName(Lang.get("profile.choose.deleted.name"))
                        .setLore(Lang.get("profile.choose.deleted.description"))
                        .setAction(player -> switchTo(new DeletedProfileInventory(), player, interactInventory, Sound.UI_BUTTON_CLICK)));

        CustomItemStack disconnectIcon = new CustomItemStack(Material.PAPER)
                                                 .setName(Lang.get("profile.choose.quit.name"))
                                                 .setLore(Lang.get("profile.choose.quit.description"))
                                                 .setTexture(17)
                                                 .setAction(player -> player.kickPlayer(Lang.get("profile.choose.quit.message")));
        interactInventory.setItem(39, disconnectIcon);
        interactInventory.setItem(40, disconnectIcon);
        interactInventory.setItem(41, disconnectIcon);
    }

    /**
     * Format the time elapsed since a date, for example: 2j 3h 10m.
     *
     * @param timestamp date, in milliseconds
     * @return the elapsed time
     */
    public static String formatDuration(long timestamp) {
        long seconds = (System.currentTimeMillis() - timestamp) / 1000;
        long days = seconds / (24 * 60 * 60);
        seconds %= (24 * 60 * 60);

        long hours = seconds / (60 * 60);
        seconds %= (60 * 60);

        long minutes = seconds / 60;
        seconds %= 60;
        StringBuilder sb = new StringBuilder();

        if (days > 0) sb.append(days).append(Lang.get("time.unit.days"));
        if (hours > 0) sb.append(hours).append(Lang.get("time.unit.hours"));
        if (minutes > 0) sb.append(minutes).append(Lang.get("time.unit.minutes"));
        if (seconds > 0 || sb.length() == 0) sb.append(seconds).append(Lang.get("time.unit.seconds"));

        return sb.toString().trim();
    }
}
