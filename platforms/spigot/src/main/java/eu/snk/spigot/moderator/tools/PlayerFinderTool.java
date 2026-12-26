/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.moderator.tools;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.ui.CustomGUI;
import eu.snk.api.ui.inventory.InteractInventory;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.common.utils.STPRequest;
import eu.snk.spigot.moderator.ModeratorTool;
import eu.snk.spigot.moderator.ModeratorTools;
import eu.snk.spigot.util.SkullCreator;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/** Teleports to a random player, or to a player chosen in a menu. */
public class PlayerFinderTool extends ModeratorTool {
    /** Create the tool. */
    public PlayerFinderTool() {
        super(ModeratorTools.PLAYER_FINDER);
    }

    @Override
    protected void onInit(SnkPlayer snkPlayer, Player player, CustomItemStack customItemStack) {
        // Nothing
    }

    @Override
    public void onInteract(SnkPlayer snkPlayer, Player player, Action action) {
        // The tool has been clicked in the inventory or dropped
        if (action == null) {
            teleportToRandomPlayer(snkPlayer, player);
            return;
        }

        switch (action) {
            case RIGHT_CLICK_AIR:
            case RIGHT_CLICK_BLOCK:
                new PlayerFinderInventory().openGui(player);
                break;
            case LEFT_CLICK_AIR:
            case LEFT_CLICK_BLOCK:
                toggleSpectator(player);
                break;
            default:
                break;
        }
    }

    private void teleportToRandomPlayer(SnkPlayer snkPlayer, Player player) {
        List<SnkPlayer> players = new ArrayList<>();
        for (SnkServer proxy : getProxies()) {
            for (SnkPlayer target : proxy.getPlayerList()) {
                if (target.getPower() < RankList.MODERATOR.getPower() && !target.getName().equals(player.getName())) {
                    players.add(target);
                }
            }
        }

        if (players.isEmpty()) {
            player.sendMessage(Lang.get("player-finder.none"));
            return;
        }

        SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(snkPlayer);
        if (moderator == null) return;

        SnkPlayer target = players.get(ThreadLocalRandom.current().nextInt(players.size()));
        moderator.setCible(target.getName());

        player.sendMessage(Lang.get("player-finder.teleporting", "player", target.getName()));
        Redis.publishJson(RedisTopics.STP, new STPRequest(player.getName(), target.getName()));
    }

    private static void toggleSpectator(Player player) {
        if (player.getGameMode() == GameMode.ADVENTURE) {
            player.setGameMode(GameMode.SPECTATOR);
        } else {
            player.setGameMode(GameMode.ADVENTURE);
            player.setAllowFlight(true);
            player.setFlying(true);
        }
    }

    /**
     * The proxies are registered as private servers, and know every player of the network.
     */
    private static List<SnkServer> getProxies() {
        // TODO: replace with SnkServerType.PROXY
        return SnkAPI.get().getServerManager().getListServer(SnkServerType.PRIVATE);
    }

    /** List of the players of the server. */
    public static class PlayerFinderInventory extends CustomGUI {
        private final int page;

        /** Open the first page. */
        public PlayerFinderInventory() {
            this(0);
        }

        /**
         * Open a page.
         *
         * @param page number of the page, from 0
         */
        public PlayerFinderInventory(int page) {
            super(6, Lang.get("player-finder.title"));

            this.page = page;
        }

        @Override
        protected void buildGui(SnkPlayer snkPlayer, InteractInventory inventory) {
            // The last line contains the buttons
            int pageSize = inventory.getSize() - 9;

            inventory.setItem(inventory.getSize() - 1,
                    new CustomItemStack(Material.ARROW)
                            .setName(Lang.get("menu.next-page"))
                            .setAction(player -> new PlayerFinderInventory(page + 1).openGui(player)));
            inventory.setItem(inventory.getSize() - 2,
                    new CustomItemStack(Material.ARROW)
                            .setName(Lang.get("menu.previous-page"))
                            .setAction(player -> new PlayerFinderInventory(Math.max(page - 1, 0)).openGui(player)));

            List<String> uuids = new ArrayList<>();
            getProxies().forEach(proxy -> uuids.addAll(proxy.getPlayerUUIDList()));

            int slot = 0;
            for (int i = page * pageSize; i < uuids.size() && slot < pageSize; i++) {
                SnkPlayer target = SnkPlayer.getPlayer(UUID.fromString(uuids.get(i)));
                if (target == null || !target.isConnected()) continue;

                inventory.setItem(slot, createIcon(snkPlayer, target));
                slot++;
            }
        }

        private static CustomItemStack createIcon(SnkPlayer viewer, SnkPlayer target) {
            CustomItemStack icon = new CustomItemStack(SkullCreator.itemFromName(target.getName()))
                                           .setName(Lang.get("player-finder.player.name", "rank", target.getRank().getPrefix(), "player",
                                                   target.getName()));

            if (target.getUUID().equals(viewer.getUUID())) {
                icon.addLineToLore(Lang.get("player-finder.player.yourself"));
                return icon;
            }

            return icon.setLore(Lang.get("player-finder.player.description", "server", target.getCurrentServer())).setAction(player -> {
                player.closeInventory();
                Redis.publishJson(RedisTopics.STP, new STPRequest(player.getName(), target.getName()));
            });
        }
    }
}
