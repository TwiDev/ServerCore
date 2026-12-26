/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.messages;

import eu.snk.api.SnkAPI;
import eu.snk.api.players.SnkPlayer;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;

import java.util.Collection;
import java.util.UUID;

/**
 * Builds a chat message made of several parts, each with its own click and hover text. The same code works on Spigot and on BungeeCord.
 *
 * <pre>{@code
 * TextComponentBuilder message = TextComponentBuilder.createTextComponent("Need help? ");
 * message.appendNewComponentBuilder("Click here")
 *         .setHover("Open Discord")
 *         .setOnClick(ClickEvent.Action.OPEN_URL, "https://discord.gg/example");
 * message.sendTo(player);
 * }</pre>
 *
 * <p>{@link #appendNewComponentBuilder(String)} returns the new part: the next calls change this part, and {@link #sendTo(String)}
 * always sends the whole message.
 */
public abstract class TextComponentBuilder {
    private final TextComponent textComponent;
    private final TextComponent textLinkTo;

    /**
     * Create the first part of a message.
     *
     * @param textComponent part to change
     */
    protected TextComponentBuilder(TextComponent textComponent) {
        this.textLinkTo = null;
        this.textComponent = textComponent;
    }

    /**
     * Create the next part of a message.
     *
     * @param tcL first part, which contains the whole message
     * @param tc part to change
     */
    protected TextComponentBuilder(TextComponent tcL, TextComponent tc) {
        this.textLinkTo = tcL;
        this.textComponent = tc;
    }

    /**
     * Create an empty message.
     *
     * @return the message
     */
    public static TextComponentBuilder createTextComponent() {
        return createTextComponent(new TextComponent());
    }

    /**
     * Create a message.
     *
     * @param text text of the first part
     * @return the message
     */
    public static TextComponentBuilder createTextComponent(String text) {
        return createTextComponent(new TextComponent(text));
    }

    /**
     * Create a message.
     *
     * @param tc first part
     * @return the message
     */
    public static TextComponentBuilder createTextComponent(TextComponent tc) {
        if (SnkAPI.get().isBungee())
            return new TextComponentBungee(tc);
        else
            return new TextComponentSpigot(tc);
    }

    private static TextComponentBuilder createTextComponent(TextComponent tcL, TextComponent tc) {
        if (SnkAPI.get().isBungee())
            return new TextComponentBungee(tcL, tc);
        else
            return new TextComponentSpigot(tcL, tc);
    }

    @Override
    public TextComponentBuilder clone() {
        return createTextComponent(getTotalTextComponent());
    }

    /**
     * Replace the text of this part.
     *
     * @param text new text
     * @return this object
     */
    public TextComponentBuilder setText(String text) {
        this.textComponent.setText(text);
        return this;
    }

    /**
     * Add text at the end of this part, with the same click and hover text.
     *
     * @param text text to add
     * @return this object
     */
    public TextComponentBuilder appendText(String text) {
        this.textComponent.setText(this.textComponent.getText() + text);
        return this;
    }

    /**
     * Add a part to the message.
     *
     * @param textComponentBuilder part to add
     * @return this object
     */
    public TextComponentBuilder append(TextComponentBuilder textComponentBuilder) {
        this.textComponent.addExtra(textComponentBuilder.getActualTextComponent());
        return this;
    }

    /**
     * Add a part to the message.
     *
     * @param textComponent part to add
     * @return this object
     */
    public TextComponentBuilder append(TextComponent textComponent) {
        this.textComponent.addExtra(textComponent);
        return this;
    }

    /**
     * Add a part to the message, and continue with this new part.
     *
     * @param text text of the new part
     * @return the new part
     */
    public TextComponentBuilder appendNewComponentBuilder(String text) {
        TextComponentBuilder tcb = createTextComponent(this.getTotalTextComponent(), new TextComponent(text));
        this.append(tcb);
        return tcb;
    }

    /**
     * Show a text when the mouse is over this part.
     *
     * @param hover text to show
     * @return this object
     */
    public TextComponentBuilder setHover(String hover) {
        this.textComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(hover).create()));
        return this;
    }

    /**
     * Do something when the player clicks on this part.
     *
     * @param clickEvent what to do
     * @param text link, command or text of the action
     * @return this object
     */
    public TextComponentBuilder setOnClick(ClickEvent.Action clickEvent, String text) {
        this.textComponent.setClickEvent(new ClickEvent(clickEvent, text));
        return this;
    }

    /**
     * Write this part in bold.
     *
     * @param bool true for bold
     * @return this object
     */
    public TextComponentBuilder setBold(boolean bool) {
        this.textComponent.setBold(bool);
        return this;
    }

    /**
     * Change the color of this part.
     *
     * @param chatColor new color
     * @return this object
     */
    public TextComponentBuilder setColor(ChatColor chatColor) {
        this.textComponent.setColor(chatColor);
        return this;
    }

    /**
     * Write a text in the chat of the player when he clicks on this part while holding shift.
     *
     * @param insertion text to write
     * @return this object
     */
    public TextComponentBuilder setInsertion(String insertion) {
        this.textComponent.setInsertion(insertion);
        return this;
    }

    /** {@return the current part} */
    public TextComponent getActualTextComponent() {
        return this.textComponent;
    }

    /** {@return the whole message} */
    public TextComponent getTotalTextComponent() {
        if (textLinkTo != null)
            return textLinkTo;
        else
            return textComponent;
    }

    /**
     * Send the message to a player of this server.
     *
     * @param snkPlayer player who receives the message, or null
     */
    public void sendTo(SnkPlayer snkPlayer) {
        if (snkPlayer != null) sendTo(snkPlayer.getName());
    }

    /**
     * Send a simple message to a player of this server.
     *
     * @param snkPlayer player who receives the message
     * @param message text to send
     */
    public static void sendTo(SnkPlayer snkPlayer, String message) {
        createTextComponent(message).sendTo(snkPlayer);
    }

    /**
     * Send the message to a player of this server.
     *
     * @param playerID unique id of the player
     */
    public void sendTo(UUID playerID) {
        sendTo(SnkAPI.get().getPlayerManager().getPlayer(playerID));
    }

    /**
     * Send the message to a player of this server. Nothing happens if he is not there.
     *
     * @param name name of the player
     */
    public abstract void sendTo(String name);

    /**
     * Send a simple message to a player of this server.
     *
     * @param playerUUID name of the player
     * @param message text to send
     */
    public static void sendTo(String playerUUID, String message) {
        createTextComponent(message).sendTo(playerUUID);
    }

    /**
     * Send the message to several players of this server.
     *
     * @param snkPlayers players who receive the message
     */
    public void sendToPlayers(Collection<SnkPlayer> snkPlayers) {
        snkPlayers.forEach(this::sendTo);
    }
    /**
     * Send the message to several players of this server.
     *
     * @param namePlayerList names of the players
     */
    public void sendToNames(Collection<String> namePlayerList) {
        namePlayerList.forEach(this::sendTo);
    }
}
