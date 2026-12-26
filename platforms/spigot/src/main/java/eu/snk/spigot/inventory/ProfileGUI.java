/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.inventory;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.ui.CustomGUI;
import eu.snk.api.ui.inventory.InteractInventory;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.api.utils.Title;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/**
 * Base of the menus used to manage the game profiles.
 */
public abstract class ProfileGUI extends CustomGUI {
    /** Slots where the profiles are placed. */
    protected static final int[] PROFILE_SLOTS = {10, 11, 12, 13, 14, 15, 19, 20, 21, 22, 23, 24};

    /**
     * Create a menu of five lines.
     *
     * @param title text displayed at the top
     */
    protected ProfileGUI(String title) {
        super(5, title);
    }

    @Override
    public void openGui(Player player) {
        // This character of the resource pack hides the screen behind the menu
        Title.sendTitle(player, "☻", null, 0, 999999, 20);

        ProfileInteractInventory inventory = new ProfileInteractInventory(getSize(), getTitle());
        this.constructGui(SnkPlayer.getPlayer(player.getName()), inventory);

        player.openInventory(inventory.getInventory());
    }

    @Override
    protected void buildGui(SnkPlayer snkPlayer, InteractInventory interactInventory) {}

    /**
     * Place the items of the menu.
     *
     * @param snkPlayer player who sees the menu
     * @param interactInventory inventory to fill
     */
    protected abstract void constructGui(SnkPlayer snkPlayer, ProfileInteractInventory interactInventory);

    /**
     * Leave this menu for another one, without the check done when a player closes the menu himself.
     *
     * @param gui menu to open
     * @param player player who sees the menu
     * @param current menu to leave
     * @param sound sound played to the player
     */
    protected static void switchTo(CustomGUI gui, Player player, ProfileInteractInventory current, Sound sound) {
        player.playSound(player.getLocation(), sound, 1, 1);
        current.setCheckClose(false);
        gui.openGui(player);
    }

    /**
     * Add the background and the button to go back to the profile selection.
     *
     * @param inventory inventory to fill
     */
    protected static void addBackButton(ProfileInteractInventory inventory) {
        inventory.setItem(44, new CustomItemStack(Material.MAP).setName("").setLore("").setTexture(3));
        inventory.setItem(8,
                new CustomItemStack(Material.PAPER)
                        .setName(Lang.get("menu.back"))
                        .setTexture(8)
                        .setAction(player -> switchTo(new ChooseProfileInventory(), player, inventory, Sound.UI_BUTTON_CLICK)));
    }
}
