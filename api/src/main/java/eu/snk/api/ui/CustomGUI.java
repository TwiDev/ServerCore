/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.ui.bedrock.handler.UIHandler;
import eu.snk.api.ui.inventory.InteractInventory;
import eu.snk.api.ui.model.PaneModel;
import eu.snk.api.utils.CustomItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.geysermc.cumulus.Form;
import org.geysermc.floodgate.api.FloodgateApi;

/**
 * Menu displayed in an inventory.
 *
 * <p>A subclass places the items in {@link #buildGui(SnkPlayer, InteractInventory)}, each with its own action. The menu is opened with
 * {@link #openGui(Player)}:
 *
 * <pre>{@code
 * public class HelloMenu extends CustomGUI {
 *     public HelloMenu() {
 *         super(3, "Hello");
 *     }
 *
 *     @Override
 *     protected void buildGui(SnkPlayer snkPlayer, InteractInventory inventory) {
 *         inventory.setItem(13, new CustomItemStack(Material.PAPER)
 *                 .setName("Say hello")
 *                 .setAction(player -> player.chat("Hello!")));
 *     }
 * }
 * }</pre>
 */
public abstract class CustomGUI {
    private String title;

    private final int size;

    private final boolean hasBedrockAdaptation;

    private boolean refresh = false, fullRefresh = true;

    private PaneModel paneModel;

    /** {@return the number of slots} */
    public int getSize() {
        return size;
    }

    /**
     * Create a menu.
     *
     * @param countOfLines number of lines, from 1 to 6
     * @param title text displayed at the top
     */
    public CustomGUI(int countOfLines, String title) {
        this.title = title;
        this.size = 9 * countOfLines;
        this.hasBedrockAdaptation = false;
    }

    /**
     * Create a menu without title.
     *
     * @param countOfLines number of lines, from 1 to 6
     */
    public CustomGUI(int countOfLines) {
        this.title = "N/A";
        this.size = 9 * countOfLines;
        this.hasBedrockAdaptation = false;
    }

    /**
     * Create a menu which may have another version for the Bedrock players.
     *
     * @param title text displayed at the top
     * @param countOfLines number of lines, from 1 to 6
     * @param hasBedrockAdaptation true if the Bedrock players must not see the inventory
     */
    public CustomGUI(String title, int countOfLines, boolean hasBedrockAdaptation) {
        this.title = title;
        this.size = 9 * countOfLines;
        this.hasBedrockAdaptation = hasBedrockAdaptation;
    }

    /**
     * Show the menu to a Bedrock player. Does nothing by default.
     *
     * @param player Bedrock player
     * @param inventory default form
     */
    public void openBedrock(Player player, Form inventory) {}

    /** {@return if the menu is updated while it is open} */
    public boolean isRefresh() {
        return refresh;
    }

    /**
     * Choose if the menu is updated while it is open.
     *
     * @param refresh true to update it
     */
    public void setRefresh(boolean refresh) {
        this.refresh = refresh;
    }

    /** {@return if every item is replaced at each update} */
    public boolean isFullRefresh() {
        return fullRefresh;
    }

    /**
     * Choose if every item is replaced at each update.
     *
     * @param fullRefresh true to replace every item
     */
    public void setFullRefresh(boolean fullRefresh) {
        this.fullRefresh = fullRefresh;
    }

    /**
     * Build the menu and show it.
     *
     * @param player player who sees the menu
     */
    public void openGui(Player player) {
        this.openGui(player, false);
    }

    /**
     * Build the menu and show it.
     *
     * @param player player who sees the menu
     * @param forceReopen true to open the inventory without linking it to this menu
     */
    public void openGui(Player player, boolean forceReopen) {
        if (FloodgateApi.getInstance().isFloodgatePlayer(player.getUniqueId())) {
            if (hasBedrockAdaptation) {
                Form form = UIHandler.getMessageWindow(Lang.get("menu.bedrock-unavailable"), Lang.get("menu.bedrock-unavailable-title"));

                openBedrock(player, form);
                UIHandler.showToPlayer((JavaPlugin) SnkAPI.get().getPlugin(), form, player);
                return;
            }
        }

        InteractInventory inventory = new InteractInventory(this.getSize(), this.getTitle());
        inventory.setRefresh(refresh);

        if (paneModel != null) {
            CustomItemStack pane = new CustomItemStack(paneModel.getMaterial());

            for (int slot : paneModel.getSlots().getSlots()) {
                inventory.setItem(slot, pane);
            }
        }

        this.buildGui(SnkAPI.get().getPlayerManager().getPlayer(player.getName()), inventory);

        if (forceReopen) {
            player.openInventory(inventory.getInventory());
            return;
        }

        inventory.setParent(this);

        player.openInventory(inventory.getInventory());
    }

    /**
     * Place the items of the menu.
     *
     * @param snkPlayer player who sees the menu
     * @param inventory inventory to fill
     */
    protected abstract void buildGui(SnkPlayer snkPlayer, InteractInventory inventory);

    /**
     * Called when the menu is updated while it is open.
     *
     * @param player player who sees the menu
     * @param interactInventory items of the menu
     * @param inventory displayed inventory
     * @return false to stop the updates
     */
    public boolean onUpdate(Player player, InteractInventory interactInventory, Inventory inventory) {
        return true;
    }

    /** {@return the text displayed at the top} */
    protected String getTitle() {
        return this.title;
    }

    /**
     * Change the text displayed at the top.
     *
     * @param title new title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /** {@return the decoration of the menu, or null} */
    public PaneModel getPaneModel() {
        return paneModel;
    }

    /**
     * Change the decoration of the menu.
     *
     * @param paneModel new decoration, or null
     */
    public void setPaneModel(PaneModel paneModel) {
        this.paneModel = paneModel;
    }
}
