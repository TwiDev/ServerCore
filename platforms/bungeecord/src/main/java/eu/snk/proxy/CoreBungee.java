/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy;

import org.redisson.api.RedissonClient;
import eu.snk.common.database.Database;
import ch.twidev.swiftlogin.api.SwiftLogin;
import ch.twidev.swiftlogin.api.SwiftLoginProvider;
import ch.twidev.swiftlogin.api.players.SwiftPlayer;
import com.google.gson.Gson;
import de.dytanic.cloudnet.driver.CloudNetDriver;
import de.dytanic.cloudnet.driver.service.ServiceInfoSnapshot;
import de.dytanic.cloudnet.driver.service.ServiceTask;
import eu.snk.api.SnkAPI;
import eu.snk.api.drivers.DriverType;
import eu.snk.api.drivers.Drivers;
import eu.snk.api.drivers.sql.SQLConnection;
import eu.snk.api.environment.Environment;
import eu.snk.api.lang.Lang;
import eu.snk.api.messages.TextComponentBuilder;
import eu.snk.api.platform.PlatformType;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.players.data.DisconnectedPlayers;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.servers.UpdatedServerStatus;
import eu.snk.api.servers.utils.ServerIP;
import eu.snk.common.CoreAPI;
import eu.snk.common.CorePlugin;
import eu.snk.common.players.NetworkPlayer;
import eu.snk.common.players.PlayerManager;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.common.relationships.RelationshipManager;
import eu.snk.common.servers.Server;
import eu.snk.common.utils.CommandRequest;
import eu.snk.common.utils.NetworkConfig;
import eu.snk.common.utils.STPRequest;
import eu.snk.common.utils.TPRequest;
import eu.snk.proxy.balancer.ServerBalancers;
import eu.snk.proxy.cloud.CloudListener;
import eu.snk.proxy.commands.HubCommand;
import eu.snk.proxy.commands.MsgCommand;
import eu.snk.proxy.commands.ReplyCommand;
import eu.snk.proxy.commands.SquadChatCommand;
import eu.snk.proxy.commands.StoreAdminCommand;
import eu.snk.proxy.commands.mod.CacheCommand;
import eu.snk.proxy.commands.mod.DynamixCommand;
import eu.snk.proxy.commands.mod.InfosCommand;
import eu.snk.proxy.commands.mod.MoveCommand;
import eu.snk.proxy.commands.mod.STPCommand;
import eu.snk.proxy.commands.mod.StaffListCommand;
import eu.snk.proxy.commands.mod.WhoisCommand;
import eu.snk.proxy.commands.mod.cancel.UnBanCommand;
import eu.snk.proxy.commands.mod.cancel.UnMuteCommand;
import eu.snk.proxy.commands.mod.punish.BanCommand;
import eu.snk.proxy.commands.mod.punish.KickCommand;
import eu.snk.proxy.commands.mod.punish.MuteCommand;
import eu.snk.proxy.commands.mod.staff.StaffCommand;
import eu.snk.proxy.limbo.LimboServer;
import eu.snk.proxy.listeners.LoginListener;
import eu.snk.proxy.tasks.CacheTask;
import lombok.Getter;
import net.md_5.bungee.BungeeCord;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.api.plugin.PluginManager;
import net.md_5.bungee.conf.YamlConfig;
import org.redisson.api.map.event.EntryExpiredListener;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Plugin of the proxies.
 *
 * <p>It checks the players who join the network, sends them to a server, executes the global commands and saves the data of the players
 * who leave. The proxies and the game servers talk through the Redis channels of {@link RedisTopics}.
 */
public class CoreBungee extends Plugin implements CorePlugin {
    /** Running plugin. */
    @Getter private static CoreBungee instance;

    /** API started by this plugin. */
    @Getter private CoreAPI api;

    /** Address of this proxy. */
    @Getter private ServerIP serverIP;

    /** Connection to the database of the login plugin. */
    @Getter private Drivers<SQLConnection> jSql;

    /** Virtual server where the players wait. */
    @Getter private LimboServer limboServer;

    /** Plugin which checks the identity of the players. */
    @Getter private SwiftLogin<ProxiedPlayer> swiftLogin;

    private InfosCommand infosCommand;

    private String serverName = "unknown_proxy";

    private int maxPlayers;

    @Override
    @SuppressWarnings("unchecked")
    public void onEnable() {
        instance = this;

        // First of all: some enums keep the texts
        Lang.load(this.getDataFolder(), NetworkConfig.LANGUAGE);

        this.swiftLogin = ((SwiftLoginProvider<ProxiedPlayer>) getProxy().getPluginManager().getPlugin("SwiftLogin")).getImplementation();

        this.initProxyInfo();
        this.api = new CoreAPI(this);
        this.limboServer = new LimboServer();

        this.registerListeners();
        this.registerCommands();
        this.registerTopics();

        CacheTask.constructScheduler();

        this.jSql = new Drivers<>(new Environment(DriverType.MYSQL, CoreAPI.DATA_FOLDER + "jsql.properties"));

        limboServer.initServer();
    }

    /**
     * Read the address, the slots and the CloudNet name of this proxy.
     */
    private void initProxyInfo() {
        YamlConfig config = (YamlConfig) BungeeCord.getInstance().getConfigurationAdapter();

        this.maxPlayers = config.getInt("slots", 500);
        this.serverIP = config.getListeners()
                                .stream()
                                .findFirst()
                                .map(listener -> new ServerIP(listener.getHost().getHostName(), listener.getHost().getPort()))
                                .orElse(new ServerIP("127.0.0.1", 25577));

        CloudNetDriver.getInstance()
                .getCloudServiceProvider()
                .getCloudServicesByGroup("Proxy")
                .stream()
                .filter(service -> service.getConnectAddress().getPort() == serverIP.getPort())
                .findAny()
                .ifPresent(service -> this.serverName = service.getName());
    }

    private void registerListeners() {
        ServerBalancers serverBalancers = new ServerBalancers();
        serverBalancers.initBalancers();

        LoginListener loginListener = new LoginListener();

        PluginManager pluginManager = getProxy().getPluginManager();
        pluginManager.registerListener(this, loginListener);
        pluginManager.registerListener(this, serverBalancers);
        pluginManager.registerListener(this, limboServer);

        swiftLogin.getEventProvider().registerListener(loginListener);
        CloudNetDriver.getInstance().getEventManager().registerListener(new CloudListener());
    }

    private void registerCommands() {
        this.infosCommand = new InfosCommand();

        // LinkCommand, MaintenanceCommand and ProxyCommand are not registered on purpose
        List<Command> commands = List.of(
                // Players
                new HubCommand(), new MsgCommand(), new ReplyCommand(), new SquadChatCommand(),
                // Moderators
                new BanCommand(), new KickCommand(), new MuteCommand(), new UnBanCommand(), new UnMuteCommand(), infosCommand,
                new StaffCommand(), new StaffListCommand(), new STPCommand(), new WhoisCommand(),
                // Administrators
                new CacheCommand(), new DynamixCommand(), new MoveCommand(), new StoreAdminCommand());

        commands.forEach(command -> getProxy().getPluginManager().registerCommand(this, command));
    }

    /**
     * Listen to the messages sent by the other servers of the network.
     */
    private void registerTopics() {
        RedissonClient redis = Redis.client();
        Redis.subscribeJson(redis, RedisTopics.DISCONNECTED_PLAYERS, DisconnectedPlayers.class, this::onPlayerSaved);
        Redis.subscribe(redis, RedisTopics.HUB, playerName -> connect(playerName, ServerBalancers.LOBBY_BALANCER));
        Redis.subscribeJson(redis, RedisTopics.STP, STPRequest.class, this::onTeleportRequest);
        Redis.subscribe(redis, RedisTopics.CONNECT_TO_SERVER, message -> {
            TPRequest request = new Gson().fromJson(message, TPRequest.class);
            connect(request.getAuthorName(), request.getServer());
        });
        Redis.subscribeJson(redis, RedisTopics.BUNGEE_COMMAND, CommandRequest.class, this::onCommandRequest);
        Redis.subscribeJson(redis, Server.SERVER_TOPIC, UpdatedServerStatus.class, this::onServerStatus);

        RelationshipManager.getInstance().getRequests().addListener(
                (EntryExpiredListener<Integer, String>) event -> onFriendRequestExpired(event.getKey(), event.getValue()));
    }

    private static void connect(String playerName, String serverName) {
        ProxiedPlayer player = ProxyServer.getInstance().getPlayer(playerName);

        if (player != null) player.connect(ProxyServer.getInstance().getServerInfo(serverName));
    }

    /**
     * A game server has saved the data of a player who left.
     */
    private void onPlayerSaved(DisconnectedPlayers disconnectedPlayer) {
        UUID uuid = disconnectedPlayer.getUuid();
        NetworkPlayer networkPlayer = new NetworkPlayer(uuid);

        if (PlayerManager.getQueuedDisconnectPlayers().asMap().containsKey(uuid)) {
            // The player left the network
            PlayerManager.getQueuedDisconnectPlayers().invalidate(uuid);
            networkPlayer.clearPlayer();
        } else {
            // The player only left the game server
            networkPlayer.clearProfile();
        }
    }

    private void onTeleportRequest(STPRequest request) {
        ProxiedPlayer author = ProxyServer.getInstance().getPlayer(request.getAuthorName());
        ProxiedPlayer target = ProxyServer.getInstance().getPlayer(request.getTargetName());
        if (author == null || !author.isConnected()) return;

        if (target == null || !target.isConnected()) {
            author.sendMessage(Lang.get("proxy.player-offline"));
            return;
        }

        ServerInfo targetServer = target.getServer().getInfo();
        if (!author.getServer().getInfo().getName().equals(targetServer.getName())) {
            author.connect(targetServer);
        }

        Redis.publishJson(RedisTopics.TP, new TPRequest(request.getAuthorName(), request.getTargetName(), targetServer.getName()));
    }

    private void onCommandRequest(CommandRequest request) {
        ProxiedPlayer player = ProxyServer.getInstance().getPlayer(request.requester());
        if (player == null || !player.isConnected()) return;

        if (request.command().equals("infos")) {
            infosCommand.execute(player, request.args());
        }
    }

    private void onServerStatus(UpdatedServerStatus status) {
        String name = status.getServerName();
        if (name == null || status.getStatusType() == null) return;

        switch (status.getStatusType()) {
            case SHUTDOWN:
                Objects.requireNonNull(CloudNetDriver.getInstance().getCloudServiceProvider().getCloudServiceByName(name))
                        .provider()
                        .stop();
                break;
            case REGISTER:
                notifyModerators(Lang.get("network.server-registered", "server", name, "id", status.getServerId()));
                break;
            case DESTROY:
                if (!name.contains("Proxy")) {
                    notifyModerators(Lang.get("network.server-unavailable", "server", name, "id", status.getServerId()));
                }
                break;
            case CREATE:
                createServer(name);
                break;
            default:
                break;
        }
    }

    private void createServer(String taskName) {
        ServiceTask serviceTask = CloudNetDriver.getInstance().getServiceTaskProvider().getServiceTask(taskName);
        if (serviceTask == null) return;

        ServiceInfoSnapshot service = CloudNetDriver.getInstance().getCloudServiceFactory().createCloudService(serviceTask);
        if (service == null) return;

        notifyModerators(Lang.get("network.server-requested", "server", service.getName()));
        service.provider().start();
    }

    private void notifyModerators(String message) {
        SnkAPI.get().getModeratorManager().sendToModerators(
                TextComponentBuilder.createTextComponent(Lang.get("network.notification", "message", message)));
    }

    private void onFriendRequestExpired(int id, String playerName) {
        if (Database.relationships().find(id).isEmpty()) return;

        SnkPlayer snkPlayer = SnkPlayer.getPlayer(playerName);
        if (snkPlayer != null) snkPlayer.removeWaitingRelationship(id);

        Database.relationships().delete(id);
    }

    @Override
    public void onDisable() {
        CoreAPI.get().getServer().shutdown();
    }

    @Override
    public int getServerLimit() {
        return maxPlayers;
    }

    @Override
    public Object getPlugin() {
        return this;
    }

    @Override
    public PlatformType getPlatformType() {
        return PlatformType.BUNGEE;
    }

    @Override
    public String getServerName() {
        return serverName;
    }

    @Override
    public SnkServerType getServerType() {
        return SnkServerType.PRIVATE;
    }

    /**
     * Find the login account of a player.
     *
     * @param name name of the player
     * @return the account, or null
     */
    public SwiftPlayer getSwiftPlayer(String name) {
        return swiftLogin.getProfileManager().getProfileByName(name).orElse(null);
    }
}
