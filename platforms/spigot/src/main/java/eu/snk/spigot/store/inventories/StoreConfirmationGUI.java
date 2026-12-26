/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store.inventories;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.ui.CustomGUI;
import eu.snk.api.ui.inventory.InteractInventory;
import eu.snk.api.utils.CustomItemStack;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** Menu with a button to accept and a button to refuse. */
public class StoreConfirmationGUI extends CustomGUI {
    private final ConfirmationCallback confirmationCallback;
    private final String inventoryTitle, dealingTitle, dealingDescription;
    private final Material dealingMaterial;

    private boolean shouldExit = true;

    /**
     * Create the menu.
     *
     * @param confirmationCallback receives the answer
     * @param inventoryTitle text displayed at the top
     * @param dealingTitle name of the offer
     * @param dealingDescription description of the offer
     * @param dealingMaterial material of the icon
     */
    public StoreConfirmationGUI(ConfirmationCallback confirmationCallback, String inventoryTitle, String dealingTitle,
            String dealingDescription, Material dealingMaterial) {
        super(3, inventoryTitle);

        this.confirmationCallback = confirmationCallback;
        this.inventoryTitle = inventoryTitle;
        this.dealingTitle = dealingTitle;
        this.dealingDescription = dealingDescription;
        this.dealingMaterial = dealingMaterial;
    }

    /** {@return if the menu closes after the answer} */
    public boolean isShouldExit() {
        return shouldExit;
    }

    /**
     * Choose if the menu closes after the answer.
     *
     * @param shouldExit true to close it
     */
    public void setShouldExit(boolean shouldExit) {
        this.shouldExit = shouldExit;
    }

    /** {@return the code which receives the answer} */
    public ConfirmationCallback getConfirmationCallback() {
        return confirmationCallback;
    }

    /** {@return the text displayed at the top} */
    public String getInventoryTitle() {
        return inventoryTitle;
    }

    /** {@return the name of the offer} */
    public String getDealingTitle() {
        return dealingTitle;
    }

    /** {@return the description of the offer} */
    public String getDealingDescription() {
        return dealingDescription;
    }

    /** {@return the material of the icon} */
    public Material getDealingMaterial() {
        return dealingMaterial;
    }

    @Override
    protected void buildGui(SnkPlayer snkPlayer, InteractInventory interactInventory) {
        CustomItemStack pane = new CustomItemStack(Material.GRAY_STAINED_GLASS_PANE).setName("").setLore("");
        CustomItemStack refusePane = new CustomItemStack(Material.RED_STAINED_GLASS_PANE)
                                             .setName(Lang.get("confirmation.refuse.name"))
                                             .setLore(Lang.get("confirmation.refuse.description"))
                                             .setAction(player -> answer(player, ConfirmType.REFUSE));
        CustomItemStack acceptPane = new CustomItemStack(Material.LIME_STAINED_GLASS_PANE)
                                             .setName(Lang.get("confirmation.accept.name"))
                                             .setLore(Lang.get("confirmation.accept.description"))
                                             .setAction(player -> answer(player, ConfirmType.ACCEPT));

        for (int i = 0; i < interactInventory.getSize(); i++) {
            interactInventory.setItem(i, pane);
        }

        // Building Mid-part

        interactInventory.setItem(13, new CustomItemStack(dealingMaterial).setName(dealingTitle).setLore(dealingDescription));

        // Building Accept part

        for (int i = 0; i < interactInventory.getSize(); i++) {
            if (i % 9 < 3) {
                interactInventory.setItem(i, acceptPane);
            }
        }

        interactInventory.setItem(10,
                new CustomItemStack(Material.SLIME_BALL)
                        .setName(Lang.get("confirmation.accept.button"))
                        .setLore(Lang.get("confirmation.accept.description"))
                        .setAction(player -> answer(player, ConfirmType.ACCEPT)));

        // Building Refuse part

        for (int i = 0; i < interactInventory.getSize(); i++) {
            if (i % 9 >= 6) {
                interactInventory.setItem(i, refusePane);
            }
        }

        interactInventory.setItem(16,
                new CustomItemStack(Material.BARRIER)
                        .setName(Lang.get("confirmation.refuse.button"))
                        .setLore(Lang.get("confirmation.refuse.description"))
                        .setAction(player -> answer(player, ConfirmType.REFUSE)));
    }

    private void answer(Player player, ConfirmType confirmType) {
        confirmationCallback.onEvent(player, confirmType);

        if (shouldExit) player.closeInventory();
    }

    /** Answers of the player. */
    public enum ConfirmType {

        /** The menu was closed. */
        CANCEL,
        /** The player has refused. */
        REFUSE,
        /** The player has accepted. */
        ACCEPT

    }

    /** Receives the answer of the player. */
    public interface ConfirmationCallback {
        /**
         * Handle the answer.
         *
         * @param player player who answers
         * @param confirmType his answer
         */
        void onEvent(Player player, ConfirmType confirmType);
    }
}
