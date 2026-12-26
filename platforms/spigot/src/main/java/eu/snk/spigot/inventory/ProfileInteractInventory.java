/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.inventory;

import eu.snk.api.ui.inventory.InteractInventory;

/** Inventory which opens again if the player closes it: he must choose a game profile before playing. */
public class ProfileInteractInventory extends InteractInventory {
    private boolean checkClose = true;

    /**
     * Create an empty inventory.
     *
     * @param size number of slots, a multiple of 9
     * @param title text displayed at the top
     */
    public ProfileInteractInventory(int size, String title) {
        super(size, title);
    }

    /** {@return if the inventory opens again when the player closes it} */
    public boolean isCheckClose() {
        return checkClose;
    }

    /**
     * Allow or forbid to close the inventory.
     *
     * @param checkClose false to let the player close it
     */
    public void setCheckClose(boolean checkClose) {
        this.checkClose = checkClose;
    }
}
