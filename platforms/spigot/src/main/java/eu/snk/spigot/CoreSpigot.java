/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot;

import org.redisson.api.RedissonClient;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.FieldAccessException;
import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.platform.PlatformType;
import eu.snk.api.players.SnkNameablePlayer;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.servers.SnkServer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.servers.utils.ServerIP;
import eu.snk.common.CoreAPI;
import eu.snk.common.CorePlugin;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.common.servers.Server;
import eu.snk.common.utils.NetworkConfig;
import eu.snk.common.utils.NetworkMessage;
import eu.snk.common.utils.Notification;
import eu.snk.common.utils.Ranks;
import eu.snk.common.utils.TPRequest;
import eu.snk.spigot.commands.AdminCommand;
import eu.snk.spigot.commands.BungeeCmd;
import eu.snk.spigot.commands.CollectibleCommand;
import eu.snk.spigot.commands.FriendsCommand;
import eu.snk.spigot.commands.MerciCommand;
import eu.snk.spigot.commands.PackCommand;
import eu.snk.spigot.commands.ProfileCommand;
import eu.snk.spigot.commands.RewardCommand;
import eu.snk.spigot.commands.SettingsCommand;
import eu.snk.spigot.commands.StoreAdminCommand;
import eu.snk.spigot.commands.StoreCommand;
import eu.snk.spigot.commands.SyncCommand;
import eu.snk.spigot.commands.VanishCommand;
import eu.snk.spigot.commands.moderator.ModCommand;
import eu.snk.spigot.listeners.InventoryListener;
import eu.snk.spigot.listeners.JoinListener;
import eu.snk.spigot.moderator.ModeratorModManager;
import eu.snk.spigot.moderator.ModeratorTools;
import eu.snk.spigot.properties.ServerProperties;
import eu.snk.spigot.properties.ServerProperties.Properties;
import eu.snk.spigot.rank.Rank;
import eu.snk.spigot.store.offers.BoosterOffers;
import eu.snk.spigot.util.Toasts;
import eu.snk.tools.advancements.Advancements;
import lombok.Getter;
import net.md_5.bungee.chat.ComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Plugin of the game servers.
 *
 * <p>It registers the server on the network, loads the players who join, and adds the common features: profiles, friends, store,
 * moderation and resource pack. The configuration comes from {@code server.properties}, see {@link ServerProperties}.
 */
public class CoreSpigot extends JavaPlugin implements CorePlugin {
    /** Commands which reveal the plugins and the version of the server. */
    private static final List<String> HIDDEN_COMMANDS =
            List.of("/bukkit:?", "/bukkit:help", "/bukkit:about", "/bukkit:ver", "/ver", "/?", "/about", "/help");

    /** Running plugin. */
    @Getter private static CoreSpigot instance;

    /** API started by this plugin. */
    @Getter private CoreAPI api;

    /** Name of this server on the network. */
    @Getter private String serverName;

    /** Kind of server. */
    @Getter private SnkServerType serverType;

    /** Address of this server. */
    @Getter private ServerIP serverIP;

    /** Order of the players in the list, by rank. */
    @Getter private Rank rank;

    /** ProtocolLib, used to change the packets. */
    @Getter private ProtocolManager protocolManager;

    private Field maxPlayersField;

    private int limit = 100;

    private Advancements advancements;

    @Override
    public void onEnable() {
        instance = this;

        // First of all: some enums keep the texts
        Lang.load(this.getDataFolder(), NetworkConfig.LANGUAGE);

        log("#==========[WELCOME TO SNK-FRANCE API]===========#");
        log("# SNKFrance is now loading. Please read          #");
        log("# carefully all outputs coming from it.          #");
        log("#================================================#");

        this.initServerInfo();
        if (serverName == null || serverName.isEmpty()) {
            log(Level.SEVERE, "Plugin cannot load : Core properties are empty.");
            this.setEnabled(false);
            return;
        }

        this.api = new CoreAPI(this);
        SnkAPI.get().setNetworkBoost(null);

        for (ModeratorTools value : ModeratorTools.values()) {
            value.init();
        }

        SnkServer snkServer = api.getServer();
        if (snkServer.getServerType() == SnkServerType.AUTH) {
            Objects.requireNonNull(Bukkit.getWorld("SNK")).setDifficulty(Difficulty.PEACEFUL);
        }
        if (snkServer.getServerType() == SnkServerType.DEV) {
            snkServer.setPowerAccess(RankList.DEVELOPER.getPower());
        }

        this.rank = new Rank(this);
        rank.initScoreboard();

        this.registerCommands();

        getServer().getPluginManager().registerEvents(new JoinListener(), this);
        getServer().getPluginManager().registerEvents(new InventoryListener(), this);

        this.protocolManager = ProtocolLibrary.getProtocolManager();
        this.hideServerCommands();

        this.advancements = new Advancements(this);

        this.initChangeState();
        ModeratorModManager.init();
        this.registerTopics();

        for (World world : Bukkit.getWorlds()) {
            world.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
        }
    }

    /**
     * Read the name, the type, the address and the slots of this server from server.properties.
     */
    private void initServerInfo() {
        Properties properties = new Properties(this);
        if (!properties.exists()) return;

        this.serverName = properties.get(ServerProperties.SERVER_NAME);
        if (serverName == null) return;

        this.serverType = SnkServerType.valueOf(properties.get(ServerProperties.SERVER_TYPE).toUpperCase());
        this.serverIP = new ServerIP(properties.get(ServerProperties.SERVER_IP), properties.getInt(ServerProperties.SERVER_PORT));

        if (properties.contains(ServerProperties.SLOTS)) {
            this.limit = properties.getInt(ServerProperties.SLOTS);

            try {
                this.changeSlots(withPremiumSlots(limit));
            } catch (ReflectiveOperationException e) {
                getLogger().log(Level.WARNING, "Unable to change the slots", e);
            }
        }
    }

    private int withPremiumSlots(int slots) {
        return serverType == SnkServerType.MAIN ? slots + Server.PREMIUM_SLOTS : slots;
    }

    private void registerCommands() {
        new ProfileCommand(this);
        new PackCommand(this);
        new SettingsCommand(this);
        new FriendsCommand(this);
        new ModCommand(this);
        new BungeeCmd(this);
        new VanishCommand(this);
        new AdminCommand(this);
        new StoreCommand(this);
        new CollectibleCommand(this);
        new MerciCommand(this);
        new RewardCommand(this);

        SyncCommand syncCommand = new SyncCommand(this);
        getCommand(syncCommand.getName()).setTabCompleter(syncCommand);
        getCommand("artemispigot").setExecutor(new StoreAdminCommand());
    }

    /**
     * Prevent the players from discovering the plugins with the tab completion.
     */
    private void hideServerCommands() {
        protocolManager.addPacketListener(new PacketAdapter(this, ListenerPriority.NORMAL, PacketType.Play.Client.TAB_COMPLETE) {
            @Override
            public void onPacketReceiving(PacketEvent event) {
                try {
                    String message = event.getPacket().getSpecificModifier(String.class).read(0).toLowerCase();

                    if (!message.contains("  ") && HIDDEN_COMMANDS.stream().anyMatch(message::startsWith)) {
                        event.setCancelled(true);
                    }
                } catch (FieldAccessException e) {
                    getLogger().log(Level.WARNING, "Couldn't access field", e);
                }
            }
        });
    }

    /**
     * Listen to the messages sent by the other servers of the network.
     */
    private void registerTopics() {
        RedissonClient redis = Redis.reader();
        Redis.subscribeJson(redis, RedisTopics.TP, TPRequest.class, this::onTeleport);
        Redis.subscribeJson(redis, RedisTopics.NETWORK_MESSAGES, NetworkMessage.class, this::onNetworkMessage);
        Redis.subscribeJson(redis, RedisTopics.NETWORK_NOTIFICATIONS, Notification.class, this::onNotification);
        Redis.subscribe(redis, RedisTopics.NICK_UPDATE, message -> onNickUpdate(UUID.fromString(message)));
        Redis.subscribeJson(redis, RedisTopics.SERVER_BOOSTERS, BoosterOffers.ActualBooster.class, this::onBoosterStarted);
    }

    private void onTeleport(TPRequest request) {
        if (!request.getServer().equals(this.getServerName())) return;

        // Wait for the moderator to join this server
        Bukkit.getScheduler().runTaskLater(this, () -> {
            Player player = Bukkit.getPlayer(request.getAuthorName());
            Player target = Bukkit.getPlayer(request.getTargetName());
            if (player == null || target == null) return;

            SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(player.getName());
            if (moderator != null && moderator.isModeratorMod()) {
                moderator.setCible(target.getName());
                player.sendMessage(Lang.get("moderation.target-selected", "player", target.getName()));
            }

            player.teleport(target);
        }, 10);
    }

    private void onNetworkMessage(NetworkMessage message) {
        Player player = Bukkit.getPlayer(message.getPlayer());
        if (player == null) return;

        if (message.isComponent()) {
            player.spigot().sendMessage(ComponentSerializer.parse(message.getContent()));
        } else {
            player.sendMessage(message.getContent());
        }
    }

    private void onNotification(Notification notification) {
        Player player = Bukkit.getPlayer(notification.getPlayer());
        if (player == null) return;

        Bukkit.getScheduler().runTaskLater(
                this, () -> Toasts.send(player, notification.getIcon(), notification.getTitle(), notification.getDescription()), 40);
    }

    /**
     * Update the rank shown above the player and in the tab list.
     */
    private void onNickUpdate(UUID uuid) {
        SnkPlayer snkPlayer = SnkAPI.get().getPlayerManager().getPlayer(uuid);
        if (snkPlayer == null) return;

        Player player = Bukkit.getPlayer(snkPlayer.getName());
        if (player == null) return;

        if (!snkPlayer.isNickEnabled()) {
            rank.removePlayer(player);
            rank.addEntry(snkPlayer.getRank(), snkPlayer.getName());
            player.setScoreboard(rank.getScoreboard());
            return;
        }

        SnkNameablePlayer nameablePlayer = snkPlayer.getNameablePlayer();
        if (nameablePlayer == null) return;

        rank.getTeam(snkPlayer.getRank()).removeEntry(snkPlayer.getName());

        RankList nicknameRank = Ranks.fromPower(nameablePlayer.getNicknamePower());
        if (nicknameRank == null) {
            Bukkit.getScheduler().runTask(this, () -> player.kickPlayer(Lang.get("login.invalid-rank")));
            return;
        }

        rank.addEntry(nicknameRank, player.getDisplayName());
        rank.addEntry(nicknameRank, player.getName());
        player.setScoreboard(rank.getScoreboard());
    }

    private void onBoosterStarted(BoosterOffers.ActualBooster booster) {
        if (booster.getServerName().equals(this.getServerName())) return;

        for (Player player : Bukkit.getOnlinePlayers()) {
            SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());
            if (snkPlayer == null || snkPlayer.getRank().getPower() < RankList.SUBSCRIBER.getPower()) continue;

            player.sendMessage(Lang.get("booster.started", "booster", booster.getStoreBooster().getDisplayName(), "server",
                    booster.getServerName(), "player", booster.getAuthor()));
        }
    }

    /** {@return the notifications shown in the corner of the screen} */
    public Advancements getAdvancements() {
        return advancements;
    }

    /**
     * Update the slots of this server when its limit is changed from the network.
     */
    public void initChangeState() {
        Redis.subscribe(Redis.client(), Server.SERVER_STATE_CHANGE_TOPIC, changedServer -> {
            if (!this.getServerName().equalsIgnoreCase(changedServer)) return;

            try {
                this.changeSlots(withPremiumSlots(CoreAPI.get().getServer().getMaxPlayers()));
            } catch (ReflectiveOperationException e) {
                getLogger().log(Level.WARNING, "Unable to change the slots", e);
            }
        });
    }

    @Override
    public int getServerLimit() {
        return limit;
    }

    @Override
    public void onDisable() {
        // The API is not loaded if the properties of the server are not valid
        if (api != null) api.getServer().shutdown();

        this.getServer().shutdown();
    }

    @Override
    public Object getPlugin() {
        return this;
    }

    @Override
    public PlatformType getPlatformType() {
        return PlatformType.SPIGOT;
    }

    /**
     * Write a message in the console.
     *
     * @param message text to write
     */
    public void log(String message) {
        instance.getLogger().info(message);
    }

    /**
     * Write a message in the console.
     *
     * @param level importance of the message
     * @param message text to write
     */
    public static void log(Level level, String message) {
        instance.getLogger().log(level, message);
    }

    /**
     * Change the max players of the Bukkit server.
     *
     * <p>From ChangeSlots by MrMicky (MIT License, see THIRD_PARTY_NOTICES.md).
     *
     * @param slots the amount of players the server should allow
     * @throws ReflectiveOperationException if an error occurs
     */
    public void changeSlots(int slots) throws ReflectiveOperationException {
        Method serverGetHandle = getServer().getClass().getDeclaredMethod("getHandle");
        Object playerList = serverGetHandle.invoke(getServer());

        if (this.maxPlayersField == null) {
            this.maxPlayersField = ServerProperties.getMaxPlayersField(playerList);
        }

        this.maxPlayersField.setInt(playerList, slots);
    }
}
