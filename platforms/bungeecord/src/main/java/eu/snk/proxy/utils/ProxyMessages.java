/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.utils;

import eu.snk.api.lang.Lang;
import eu.snk.api.messages.TextComponentBuilder;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;

/**
 * Messages shared by the commands of the proxy.
 */
public final class ProxyMessages {
    /** Beginning of the messages sent by the proxy. */
    public static final String PREFIX = Lang.get("prefix");

    /** Message sent when the rank is not high enough. */
    public static final String NO_PERMISSION = Lang.get("command.no-permission-staff");

    private ProxyMessages() {}

    /**
     * Send a message with the prefix of the network.
     *
     * @param receiver player or console who receives the message
     * @param message text to send
     */
    public static void send(CommandSender receiver, String message) {
        prefixed(message).sendTo(receiver.getName());
    }

    /**
     * Send a red message with the prefix of the network.
     *
     * @param receiver player or console who receives the message
     * @param message text to send
     */
    public static void sendError(CommandSender receiver, String message) {
        prefixed(message).setColor(ChatColor.RED).sendTo(receiver.getName());
    }

    private static TextComponentBuilder prefixed(String message) {
        return TextComponentBuilder.createTextComponent(PREFIX).appendNewComponentBuilder(message);
    }
}
