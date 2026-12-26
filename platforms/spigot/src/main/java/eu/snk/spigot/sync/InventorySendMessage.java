/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.sync;

import java.util.UUID;

/** Message containing the inventory of a game profile, to save it or to give it to a player. */
public class InventorySendMessage {
    private final UUID requester;
    private final UUID profile;
    private final String name;
    private final String inventory;
    private final String armor;
    private final int statusCode;
    private int page = -1;

    /**
     * Create the message.
     *
     * @param requester unique id of the player
     * @param profile id of the game profile
     * @param name name of the player
     * @param inventory inventory as JSON
     * @param armor armor as JSON
     * @param statusCode state of the request
     */
    public InventorySendMessage(UUID requester, UUID profile, String name, String inventory, String armor, int statusCode) {
        this.requester = requester;
        this.profile = profile;
        this.name = name;
        this.inventory = inventory;
        this.armor = armor;
        this.statusCode = statusCode;
    }

    /**
     * Change the page.
     *
     * @param page number of the page
     */
    public void setPage(int page) {
        this.page = page;
    }

    /** {@return the number of the page, when the inventory is too large for one message} */
    public int getPage() {
        return this.page;
    }

    /** {@return the name of the player} */
    public String getName() {
        return this.name;
    }

    /** {@return the id of the game profile} */
    public UUID getProfile() {
        return this.profile;
    }

    /** {@return the unique id of the player} */
    public UUID getRequester() {
        return this.requester;
    }

    /** {@return the inventory as JSON} */
    public String getInventory() {
        return this.inventory;
    }

    /** {@return the armor as JSON} */
    public String getArmor() {
        return this.armor;
    }

    /** {@return the state of the request} */
    public int getStatusCode() {
        return this.statusCode;
    }
}
