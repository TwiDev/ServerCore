/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.moderator.tools;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.spigot.moderator.ModeratorTool;
import eu.snk.spigot.moderator.ModeratorTools;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;

/** Shows links to the information of the player in front of the moderator. */
public class InfosTool extends ModeratorTool {
    /** Create the tool. */
    public InfosTool() {
        super(ModeratorTools.PLAYER_INFO);
    }

    @Override
    protected void onInit(SnkPlayer snkPlayer, Player player, CustomItemStack customItemStack) {}

    @Override
    public void onInteract(SnkPlayer snkPlayer, Player player, Action action) {
        Entity result = getTargetEntity(player, 5);
        if (result instanceof Player target) {
            TextComponent base = new TextComponent();
            TextComponent resume = new TextComponent(Lang.get("player-information.summary"));
            resume.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/cmd infos " + target.getName()));
            base.addExtra(resume);
            TextComponent login = new TextComponent(Lang.get("player-information.connections"));
            login.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/cmd infos " + target.getName() + " login"));
            base.addExtra(login);
            TextComponent hist = new TextComponent(Lang.get("player-information.history"));
            hist.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/cmd infos " + target.getName() + " sanctions"));
            base.addExtra(hist);
            base.addExtra(new TextComponent(Lang.get("player-information.anticheat")));
            player.sendMessage(" ");
            player.sendMessage(Lang.get("player-information.title", "player", target.getName()));
            player.sendMessage(" ");
            player.spigot().sendMessage(base);
            player.sendMessage(" ");
        } else {
            player.sendMessage(Lang.get("moderation.no-target"));
        }
    }
}
