/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.nameable.spigot.utils;

import eu.snk.api.lang.Lang;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/** Sends large messages with a title and buttons. */
public final class MessageUtils {
    private MessageUtils() {}

    /**
     * Send a large message.
     *
     * @param player player who receives it
     * @param author topic of the message
     * @param title title
     * @param buttons buttons displayed at the end, or null
     * @param content lines of the message
     */
    public static void sendParagraphMessage(Player player, String author, String title, MessageButton[] buttons, String... content) {
        player.sendMessage(" ");
        player.sendMessage(Lang.get("paragraph.header", "author", author, "title", title));
        player.sendMessage(" ");
        for (String s : content) {
            player.sendMessage(Lang.get("paragraph.line", "line", s));
        }
        player.sendMessage(" ");

        List<TextComponent> componentList = new ArrayList<>();

        if (buttons != null) {
            for (MessageButton button : buttons) {
                componentList.add(button.getTextComponent());
            }
        }

        if (!componentList.isEmpty()) {
            componentList.add(new TextComponent(Lang.get("paragraph.click")));

            player.spigot().sendMessage(componentList.toArray(new TextComponent[0]));
        }

        player.sendMessage("");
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
