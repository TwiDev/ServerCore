/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.listeners;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.ui.CustomGUI;
import eu.snk.api.ui.inventory.InteractInventory;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.api.utils.Title;
import eu.snk.spigot.CoreSpigot;
import eu.snk.spigot.inventory.ChooseProfileInventory;
import eu.snk.spigot.inventory.DeleteProfileConfirmation;
import eu.snk.spigot.inventory.ProfileInteractInventory;
import eu.snk.spigot.moderator.ModeratorTools;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

/** Runs the actions of the menus and of the items of the moderators. */
public class InventoryListener implements Listener {
    /**
     * Run the action of the clicked item in the menus.
     *
     * @param event click in an inventory
     */
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getView().getTopInventory().getHolder();
        if (!(holder instanceof InteractInventory)) return;

        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player)) return;

        ItemStack itemStack = event.getCurrentItem();
        if (itemStack == null || itemStack.getType() == Material.AIR) return;

        CustomItemStack customItemStack = ((InteractInventory) holder).getItem(event.getRawSlot());
        if (customItemStack == null) return;

        Player player = (Player) event.getWhoClicked();
        if (customItemStack.getSimpleAction() != null) {
            customItemStack.getSimpleAction().onClick(player);
        }
        if (customItemStack.getAction() != null) {
            customItemStack.getAction().onClick(player, event.getClick());
        }
    }

    /**
     * Use the item held in the hand.
     *
     * @param event click of a player outside of a menu
     */
    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (!event.hasItem()) return;

        useModeratorTool(event, event.getPlayer(), event.getPlayer().getInventory().getItemInMainHand(), event.getAction());
    }

    /**
     * Prevent a moderator from dropping his items.
     *
     * @param event dropped item
     */
    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        useModeratorTool(event, event.getPlayer(), event.getItemDrop().getItemStack(), null);
    }

    /**
     * Prevent a moderator from moving his items.
     *
     * @param event click in an inventory
     */
    @EventHandler
    public void onClicked(InventoryClickEvent event) {
        useModeratorTool(event, (Player) event.getWhoClicked(), event.getCurrentItem(), null);
    }

    /**
     * Run a moderation tool if the item is one of them. The tools are identified by their localized name.
     *
     * @param action click done with the item in hand, or null if it has been dropped or clicked in the inventory
     */
    private static void useModeratorTool(Cancellable event, Player player, ItemStack itemStack, Action action) {
        if (itemStack == null || !itemStack.hasItemMeta() || !itemStack.getItemMeta().hasLocalizedName()) return;

        SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());
        SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(snkPlayer);
        if (moderator == null || !moderator.isModeratorMod()) return;

        String toolName = itemStack.getItemMeta().getLocalizedName();
        for (ModeratorTools tool : ModeratorTools.values()) {
            if (!tool.toString().equals(toolName)) continue;

            event.setCancelled(true);
            if (tool.getModeratorTool() != null) {
                tool.getModeratorTool().onInteract(snkPlayer, player, action);
            }
            break;
        }
    }

    /**
     * A player must select a profile: the profile menus are opened again until he does.
     *
     * @param event closed inventory
     */
    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        InventoryHolder holder = event.getView().getTopInventory().getHolder();
        if (holder instanceof ProfileInteractInventory && !((ProfileInteractInventory) holder).isCheckClose()) return;

        Player player = (Player) event.getPlayer();
        String title = event.getView().getTitle();

        if (title.equals(Lang.get("profile.choose.title"))) {
            reopen(player, new ChooseProfileInventory());
        } else if (title.equals(Lang.get("profile.delete.title")) && holder instanceof InteractInventory
                && ((InteractInventory) holder).getParent() instanceof DeleteProfileConfirmation) {
            DeleteProfileConfirmation parent = (DeleteProfileConfirmation) ((InteractInventory) holder).getParent();
            reopen(player, new DeleteProfileConfirmation(parent.getProfile()));
        }
    }

    private static void reopen(Player player, CustomGUI gui) {
        SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());
        if (snkPlayer == null) return;

        Bukkit.getScheduler().runTaskLater(CoreSpigot.getInstance(), () -> {
            if (!player.isOnline() || snkPlayer.hasProfileLoaded()) return;

            Title.sendTitle(player, "☻", null, 0, 200, 0);
            gui.openGui(player);
        }, 20);
    }
}
