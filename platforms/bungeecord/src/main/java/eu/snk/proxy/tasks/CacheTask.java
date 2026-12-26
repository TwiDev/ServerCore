/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.tasks;

import de.dytanic.cloudnet.driver.CloudNetDriver;
import de.dytanic.cloudnet.driver.service.ServiceInfoSnapshot;
import eu.snk.api.SnkAPI;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.squad.Squad;
import eu.snk.common.players.NetworkPlayer;
import eu.snk.common.players.PlayerManager;
import eu.snk.common.redis.Redis;
import eu.snk.common.servers.ServerManager;
import eu.snk.common.squad.SnkSquadManager;
import eu.snk.proxy.CoreBungee;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.scheduler.TaskScheduler;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * Common proxy side: periodically removes from redis the data which is not used anymore.
 */
public final class CacheTask {
    private static final Logger LOGGER = Logger.getLogger(CacheTask.class.getSimpleName());

    private CacheTask() {}

    /** Start the periodic cleanings. */
    public static void constructScheduler() {
        TaskScheduler scheduler = ProxyServer.getInstance().getScheduler();

        scheduler.schedule(CoreBungee.getInstance(), CacheTask::clearSquads, 15, 15, TimeUnit.MINUTES);
        scheduler.schedule(CoreBungee.getInstance(), () -> {
            clearStoppedServers();
            clearUnusedSquads();
            clearDisconnectedPlayers();
        }, 1, 2, TimeUnit.MINUTES);
    }

    /**
     * Save every squad and remove it from redis.
     */
    public static void clearSquads() {
        Redis.client().getMap(SnkSquadManager.REDIS_KEY).forEach((name, id) -> clearSquad(name.toString(), id.toString()));
    }

    private static void clearSquad(String name, String id) {
        Squad squad = SnkAPI.get().getSquadManager().getSquad(Long.parseLong(id));

        Redis.client().getBucket("squadCache:" + name).delete();
        squad.clearCache();

        LOGGER.info("Squad " + name + " cleared");
    }

    private static void clearUnusedSquads() {
        Redis.client().getMap(SnkSquadManager.REDIS_KEY).forEach((name, id) -> {
            if (!Redis.client().getBucket("squadCache:" + name).isExists()) {
                clearSquad(name.toString(), id.toString());
            }
        });
    }

    /**
     * Remove the servers whose node is offline.
     */
    private static void clearStoppedServers() {
        Redis.client().getMap(ServerManager.REDIS_MAP_KEY).forEach((name, id) -> {
            ServiceInfoSnapshot service = CloudNetDriver.getInstance().getCloudServiceProvider().getCloudServiceByName(name.toString());
            if (service == null) return;

            String nodeId = service.getServiceId().getNodeUniqueId();
            if (CloudNetDriver.getInstance().getNodeInfoProvider().getNode(nodeId) != null) return;

            SnkServer server = SnkAPI.get().getServerManager().getServer(name.toString());
            if (server == null || server.getServerType() == SnkServerType.PRIVATE || server.getServerType() == SnkServerType.UNKNOWN) {
                return;
            }

            server.shutdown();
        });
    }

    private static void clearDisconnectedPlayers() {
        Redis.client().getMap(PlayerManager.PLAYERS_MAP).forEach((name, uuid) -> {
            ProxiedPlayer proxiedPlayer = ProxyServer.getInstance().getPlayer(name.toString());
            if (proxiedPlayer != null && proxiedPlayer.isConnected()) return;

            NetworkPlayer networkPlayer = new NetworkPlayer(name.toString(), UUID.fromString(uuid.toString()));
            if (networkPlayer.hasProfileLoaded()) {
                networkPlayer.loadProfile(networkPlayer.getProfileUUID());
            }

            networkPlayer.clearPlayer();
            LOGGER.info("Player " + name + " cleared");
        });
    }
}
