/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.sync;

import com.google.gson.Gson;

import java.util.HashMap;

/** Inventory of a player, saved as JSON. The items are in Base64. */
public class InventoryData {
    private HashMap<Integer, String> itemsInSlots = new HashMap<>();

    /** Create an empty inventory. */
    public InventoryData() {}

    /**
     * Create an inventory.
     *
     * @param itemsInSlots item of each slot, in Base64
     */
    public InventoryData(HashMap<Integer, String> itemsInSlots) {
        this.itemsInSlots = itemsInSlots;
    }

    /** {@return the item of each slot, in Base64} */
    public HashMap<Integer, String> getItemsInSlots() {
        return this.itemsInSlots;
    }

    /**
     * Replace the inventory.
     *
     * @param itemsInSlots item of each slot, in Base64
     */
    public void setItemsInSlots(HashMap<Integer, String> itemsInSlots) {
        this.itemsInSlots = itemsInSlots;
    }

    /**
     * Read an inventory.
     *
     * @param json inventory as JSON
     * @return the inventory
     */
    public static InventoryData fromJson(String json) {
        return new Gson().fromJson(json, InventoryData.class);
    }
}
