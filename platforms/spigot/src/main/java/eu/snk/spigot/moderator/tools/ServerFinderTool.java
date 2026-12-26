/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.moderator.tools;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerStatus;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.ui.CustomGUI;
import eu.snk.api.ui.inventory.InteractInventory;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.common.utils.TPRequest;
import eu.snk.spigot.moderator.ModeratorTool;
import eu.snk.spigot.moderator.ModeratorTools;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;

import java.util.List;

/** Moves to another server, chosen in a menu. */
public class ServerFinderTool extends ModeratorTool {
    /** Create the tool. */
    public ServerFinderTool() {
        super(ModeratorTools.SERVER_FINDER);
    }

    @Override
    protected void onInit(SnkPlayer snkPlayer, Player player, CustomItemStack customItemStack) {}

    @Override
    public void onInteract(SnkPlayer snkPlayer, Player player, Action action) {
        new ServerCategoryInventory().openGui(player);
    }

    /** List of the servers of the same kind. */
    public static class ServerInventory extends CustomGUI {
        private final ServerCategoryInventory.ServerCategory serverCategory;

        /**
         * Create the menu.
         *
         * @param serverCategory kind of servers
         */
        public ServerInventory(ServerCategoryInventory.ServerCategory serverCategory) {
            super(6, Lang.get("server-finder.category-title", "category", serverCategory.getName()));

            this.serverCategory = serverCategory;
        }

        @Override
        protected void buildGui(SnkPlayer snkPlayer, InteractInventory interactInventory) {
            int slots = 0;
            List<SnkServer> servers = SnkAPI.get().getServerManager().getListServer(serverCategory.getServerType());
            interactInventory.setItem(49, new CustomItemStack(Material.ARROW).setName(Lang.get("server-finder.back")).setAction(player -> {
                new ServerCategoryInventory().openGui(player);
            }));

            if (servers.isEmpty()) {
                interactInventory.setItem(31, new CustomItemStack(Material.NAME_TAG).setName(Lang.get("server-finder.none")));
                return;
            }

            for (SnkServer server : servers) {
                SnkServerStatus snkServerStatus = server.getServerStatus();

                CustomItemStack customItemStack = new CustomItemStack(snkServerStatus == SnkServerStatus.ONLINE ? Material.QUARTZ_BLOCK
                                : (snkServerStatus == SnkServerStatus.PINGING)                                  ? Material.YELLOW_TERRACOTTA
                                                                                                                : Material.RED_TERRACOTTA);
                customItemStack.setName(Lang.get("server-finder.server.name", "server", server.getServerName()));
                customItemStack
                        .setLore(Lang.get("server-finder.server.description", "players", server.countOnlinePlayers(), "status",
                                server.getServerStatus().toString()))
                        .setAction(player -> {
                            player.closeInventory();
                            player.sendMessage(Lang.get("proxy.connecting", "server", server.getServerName()));
                            Redis.publishJson(RedisTopics.CONNECT_TO_SERVER, new TPRequest(player.getName(), null, server.getServerName()));
                        });

                interactInventory.setItem(slots, customItemStack);

                slots++;
            }
        }
    }

    /** List of the kinds of servers. */
    public static class ServerCategoryInventory extends CustomGUI {
        /** Create the menu. */
        public ServerCategoryInventory() {
            super(6, Lang.get("server-finder.title"));
        }

        @Override
        protected void buildGui(SnkPlayer snkPlayer, InteractInventory interactInventory) {
            int slots = 0;
            for (ServerCategory category : ServerCategory.values()) {
                interactInventory.setItem(slots,
                        new CustomItemStack(category.getMaterial())
                                .setName(Lang.get("server-finder.category.name", "category", category.getName()))
                                .setAction(player -> {
                                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);

                                    new ServerInventory(category).openGui(player);
                                }));

                slots++;
            }
        }

        /** Kinds of servers displayed in the menu. */
        @AllArgsConstructor
        @Getter
        public enum ServerCategory {
            /** Login servers. */
            AUTH(Lang.get("server-finder.category.auth"), SnkServerType.AUTH, Material.NAME_TAG),
            /** Lobbies. */
            LOBBY(Lang.get("server-finder.category.lobby"), SnkServerType.LOBBY, Material.BEACON),
            /** Game worlds. */
            MAIN(Lang.get("server-finder.category.main"), SnkServerType.MAIN, Material.BOOK),
            /** Servers of the developers. */
            DEV(Lang.get("server-finder.category.dev"), SnkServerType.DEV, Material.PAPER),
            /** Events. */
            EVENT(Lang.get("server-finder.category.event"), SnkServerType.EVENT, Material.FIREWORK_ROCKET),
            /** Virtual servers. */
            QUEUE(Lang.get("server-finder.category.queue"), SnkServerType.QUEUE, Material.PAINTING),
            /** Servers whose kind is not declared. */
            UNKNOWN(Lang.get("server-finder.category.unknown"), SnkServerType.UNKNOWN, Material.BARRIER);

            /** Name displayed in the menu. */
            private final String name;
            /** Kind of servers. */
            private final SnkServerType serverType;
            /** Material of the icon. */
            private final Material material;
        }
    }
}
