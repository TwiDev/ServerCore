/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.moderator;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkPlayer;
import eu.snk.common.moderator.NetworkModeratorManager;
import eu.snk.spigot.CoreSpigot;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.redisson.api.RMap;

import java.util.Map;
import java.util.UUID;

/** Enables and disables the moderation mode. */
public final class ModeratorModManager {
    private ModeratorModManager() {}

    /**
     * Disable the moderation mode.
     *
     * @param snkPlayer player
     * @param snkPlayerModerator moderator
     * @param player Bukkit player
     */
    public static void disableMod(SnkPlayer snkPlayer, SnkPlayerModerator snkPlayerModerator, Player player) {
        snkPlayerModerator.setMod(false);
        snkPlayerModerator.setCible("none");

        resetPlayer(player, false);

        player.sendTitle("", Lang.get("moderation.disabled.title"), 20, 40, 20);
        player.sendMessage(Lang.get("moderation.disabled.message"));

        setVanish(snkPlayerModerator, player, false, false);
    }

    private static void resetPlayer(Player player, boolean canFly) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);

        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlight(canFly);
        player.setFlying(canFly);
        player.setHealthScale(20);
        player.setHealth(player.getMaxHealth());
        player.setFoodLevel(20);
    }

    /**
     * Enable the moderation mode: the moderator receives his items and becomes invisible.
     *
     * @param snkPlayer player
     * @param snkPlayerModerator moderator
     * @param player Bukkit player
     */
    public static void enableMod(SnkPlayer snkPlayer, SnkPlayerModerator snkPlayerModerator, Player player) {
        snkPlayerModerator.setMod(true);

        resetPlayer(player, true);

        for (ModeratorTools tool : ModeratorTools.values()) {
            if (tool.getModeratorTool() != null) tool.getModeratorTool().setItem(snkPlayer, player);
        }

        player.sendTitle("", Lang.get("moderation.enabled.title"), 20, 40, 20);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1, 1);
        player.sendMessage(Lang.get("moderation.enabled.message"));

        setVanish(snkPlayerModerator, player, true, false);
    }

    /**
     * Hide or show a moderator. The other moderators always see him.
     *
     * @param snkPlayerModerator moderator
     * @param player Bukkit player
     * @param vanish true to hide him
     * @param title true to tell him
     */
    public static void setVanish(SnkPlayerModerator snkPlayerModerator, Player player, boolean vanish, boolean title) {
        snkPlayerModerator.setVanish(vanish);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);

        if (title) {
            if (vanish) {
                player.sendTitle("", Lang.get("moderation.vanish.enabled.title"), 20, 40, 20);
                player.sendMessage(Lang.get("moderation.vanish.enabled.message"));
            } else {
                player.sendTitle("", Lang.get("moderation.vanish.disabled.title"), 20, 40, 20);
                player.sendMessage(Lang.get("moderation.vanish.disabled.message"));
            }
        }

        RMap<String, String> mods = NetworkModeratorManager.getRawMap();

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (mods.containsValue(p.getName())) continue;

            if (vanish) {
                p.hidePlayer(player);
            } else {
                p.showPlayer(player);
            }
        }
    }

    /**
     * Show the state of the moderators above their hotbar.
     */
    public static void init() {
        Bukkit.getScheduler().runTaskTimerAsynchronously(CoreSpigot.getInstance(), () -> {
            for (Map.Entry<String, String> entry : NetworkModeratorManager.getRawMap().entrySet()) {
                Player player = Bukkit.getPlayer(entry.getValue());
                if (player == null) continue;

                SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(UUID.fromString(entry.getKey()));
                if (moderator == null) continue;

                String status = getStatus(player, moderator);
                if (status != null) {
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(status));
                }
            }
        }, 20, 30);
    }

    private static String getStatus(Player player, SnkPlayerModerator moderator) {
        Player target = moderator.hasCible() ? Bukkit.getPlayer(moderator.getCible()) : null;

        // The distance can only be measured in the same world
        if (target != null && target.getWorld().equals(player.getWorld())) {
            long health = Math.round((target.getHealth() / target.getHealthScale()) * 100);
            long distance = Math.round(player.getLocation().distance(target.getLocation()));

            return Lang.get("moderation.status.target", "player", target.getName(), "health", health, "distance", distance);
        }

        boolean isVanish = moderator.isVanish();
        if (moderator.isModeratorMod()) {
            return isVanish ? Lang.get("moderation.status.moderation-invisible") : Lang.get("moderation.status.moderation-visible");
        }

        return isVanish ? Lang.get("moderation.status.invisible") : null;
    }
}
