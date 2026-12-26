/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.util;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Sends large messages with a title and buttons. */
public final class MessageUtils {
    private MessageUtils() {}

    /**
     * Send a message with a title and clickable buttons to a player of this server.
     *
     * @param player player who receives the message
     * @param author name displayed at the start of the title
     * @param title title of the message
     * @param buttons buttons displayed after the text
     * @param content lines of the message
     */
    public static void sendParagraphMessage(Player player, String author, String title, MessageButton[] buttons, String... content) {
        sendParagraph(player::sendMessage, components -> player.spigot().sendMessage(components), author, title, buttons, content);
    }

    /**
     * Send a message with a title and clickable buttons to a player, whatever his server is.
     *
     * @param player player who receives the message
     * @param author name displayed at the start of the title
     * @param title title of the message
     * @param buttons buttons displayed after the text
     * @param content lines of the message
     */
    public static void sendNetworkParagraphMessage(
            SnkPlayer player, String author, String title, MessageButton[] buttons, String... content) {
        sendParagraph(player::sendMessage, player::sendMessage, author, title, buttons, content);
    }

    private static void sendParagraph(Consumer<String> textSender, Consumer<TextComponent[]> componentSender, String author, String title,
            MessageButton[] buttons, String... content) {
        textSender.accept(" ");
        textSender.accept(Lang.get("paragraph.header", "author", author, "title", title));
        textSender.accept(" ");
        for (String line : content) {
            textSender.accept(Lang.get("paragraph.spigot-line", "line", line));
        }
        textSender.accept(" ");

        if (buttons != null && buttons.length > 0) {
            List<TextComponent> components = new ArrayList<>();
            for (MessageButton button : buttons) {
                components.add(button.getTextComponent());
            }
            components.add(new TextComponent(Lang.get("paragraph.click")));

            componentSender.accept(components.toArray(new TextComponent[0]));
        }

        textSender.accept("");
    }

    /** Clickable text at the end of a message. */
    public static class MessageButton {
        TextComponent textComponent;

        final String name, hover;
        final ClickEvent clickEvent;

        /**
         * Create a button.
         *
         * @param name text of the button
         * @param hover text displayed when the mouse is over the button
         * @param clickEvent what the button does
         */
        public MessageButton(String name, String hover, ClickEvent clickEvent) {
            this.name = name;
            this.hover = hover;
            this.clickEvent = clickEvent;

            this.textComponent = new TextComponent(name);
            if (hover != null) {
                textComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(hover).create()));
            }

            if (clickEvent != null) {
                textComponent.setClickEvent(clickEvent);
            }
        }

        /** {@return the component to send} */
        public TextComponent getTextComponent() {
            return textComponent;
        }

        /** {@return the text of the button} */
        public String getName() {
            return name;
        }

        /** {@return the text displayed when the mouse is over the button} */
        public String getHover() {
            return hover;
        }

        /** {@return what the button does} */
        public ClickEvent getClickEvent() {
            return clickEvent;
        }
    }
}
