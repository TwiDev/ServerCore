/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.sync;

import java.util.HashMap;

/** Armor of a player, saved as JSON. The items are in Base64. */
public class ArmorData {
    private HashMap<Armors, String> itemsInArmor = new HashMap<>();

    /** Create an empty armor. */
    public ArmorData() {}

    /**
     * Create an armor.
     *
     * @param itemsInArmor item of each part of the body, in Base64
     */
    public ArmorData(HashMap<Armors, String> itemsInArmor) {
        this.itemsInArmor = itemsInArmor;
    }

    /** {@return the item of each part of the body, in Base64} */
    public HashMap<Armors, String> getItemsInArmor() {
        return this.itemsInArmor;
    }

    /**
     * Replace the armor.
     *
     * @param itemsInArmor item of each part of the body, in Base64
     */
    public void setItemsInArmor(HashMap<Armors, String> itemsInArmor) {
        this.itemsInArmor = itemsInArmor;
    }
}
