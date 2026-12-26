/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.utils;

import lombok.Getter;

/** Notification shown in the corner of the screen of a player, on any server. */
@Getter
public class Notification {
    /** Name of the player who sees the notification. */
    private String player;

    /** Title of the notification. */
    private String title;

    /** Text below the title. */
    private String description;

    /** Material of the icon. */
    private String icon;

    /**
     * Create the notification.
     *
     * @param player name of the player
     * @param title title
     * @param description text below the title
     * @param icon material of the icon
     */
    public Notification(String player, String title, String description, String icon) {
        this.player = player;
        this.title = title;
        this.description = description;
        this.icon = icon;
    }

    /**
     * Change the player.
     *
     * @param player name of the player
     */
    public void setPlayer(String player) {
        this.player = player;
    }

    /**
     * Change the title.
     *
     * @param title new title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Change the text.
     *
     * @param description new text
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Change the icon.
     *
     * @param icon material of the icon
     */
    public void setIcon(String icon) {
        this.icon = icon;
    }
}
