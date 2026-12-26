/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.utils;

/** Message sent to a player through the server where he is. */
public class NetworkMessage {
    private String player;
    private String content;
    private boolean isComponent;

    /**
     * Create the message.
     *
     * @param player name of the player
     * @param content text or JSON to send
     * @param isComponent true if the content is a JSON component
     */
    public NetworkMessage(String player, String content, boolean isComponent) {
        this.player = player;
        this.content = content;
        this.isComponent = isComponent;
    }

    /** {@return the name of the player} */
    public String getPlayer() {
        return player;
    }

    /**
     * Change the player.
     *
     * @param player name of the player
     */
    public void setPlayer(String player) {
        this.player = player;
    }

    /** {@return the text or JSON to send} */
    public String getContent() {
        return content;
    }

    /**
     * Change the content.
     *
     * @param content text or JSON to send
     */
    public void setContent(String content) {
        this.content = content;
    }

    /** {@return if the content is a JSON component, with links or hover texts} */
    public boolean isComponent() {
        return isComponent;
    }

    /**
     * Change the type of the content.
     *
     * @param component true if the content is a JSON component
     */
    public void setComponent(boolean component) {
        isComponent = component;
    }
}
