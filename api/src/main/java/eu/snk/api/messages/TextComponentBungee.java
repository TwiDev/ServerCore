/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.messages;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;

/** Message sent from a proxy. */
public class TextComponentBungee extends TextComponentBuilder {
    /**
     * Create the next part of a message.
     *
     * @param a first part, which contains the whole message
     * @param text part to change
     */
    public TextComponentBungee(TextComponent a, TextComponent text) {
        super(a, text);
    }

    /**
     * Create the first part of a message.
     *
     * @param text part to change
     */
    public TextComponentBungee(TextComponent text) {
        super(text);
    }

    @Override
    public void sendTo(String playerUUID) {
        ProxiedPlayer player = ProxyServer.getInstance().getPlayer(playerUUID);
        if (player != null) player.sendMessage(super.getTotalTextComponent());
    }
}
