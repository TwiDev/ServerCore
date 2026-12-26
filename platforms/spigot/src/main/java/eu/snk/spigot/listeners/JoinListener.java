/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.listeners;

import com.google.gson.Gson;
import com.viaversion.viaversion.api.Via;
import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkNameablePlayer;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.players.SnkPlayerSettings;
import eu.snk.api.players.data.Jobs;
import eu.snk.api.rank.RankList;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.utils.Title;
import eu.snk.common.moderator.NetworkModeratorManager;
import eu.snk.common.players.NetworkPlayer;
import eu.snk.common.players.ProfileData;
import eu.snk.common.redis.Redis;
import eu.snk.common.utils.NetworkConfig;
import eu.snk.common.utils.PackSignature;
import eu.snk.common.utils.Ranks;
import eu.snk.spigot.CoreSpigot;
import eu.snk.spigot.inventory.ChooseProfileInventory;
import eu.snk.spigot.moderator.ModeratorModManager;
import eu.snk.spigot.rank.Rank;
import eu.snk.spigot.store.StoreBar;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import org.bukkit.event.server.ServerListPingEvent;
import org.redisson.api.RedissonClient;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

/** Follows the players of this server: arrival, resource pack, chat, commands and departure. */
public class JoinListener implements Listener {
    /** Redis list of the players who already downloaded the resource pack. */
    private static final String LOADED_PACKS_LIST = "pack/list";

    private final RedissonClient redis;

    /** Create the listener. The API must be started. */
    public JoinListener() {
        this.redis = Redis.client();
    }

    /**
     * Prepare the player: rank, choice of the game profile, resource pack and moderation mode.
     *
     * @param e arrival of the player
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        e.setJoinMessage(null);

        SnkPlayer snkPlayer = SnkAPI.get().getPlayerManager().getPlayer(player.getName());
        if (snkPlayer == null) {
            player.kickPlayer(Lang.get("login.data-error"));
            return;
        }

        SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(snkPlayer);
        boolean isInMod = moderator != null && moderator.isModeratorMod();

        if (isGameServer() && !isInMod) {
            hideScreen(player);
        }

        SnkAPI.get().getServer().setPlayerInServer(snkPlayer);
        snkPlayer.setCurrentServer(SnkAPI.get().getServerName());

        if (!initRank(player, snkPlayer)) return;

        if (isGameServer()) {
            if (isInMod) {
                loadModeratorProfile(player, snkPlayer);
            } else {
                chooseProfile(player);
            }
        }

        Bukkit.getScheduler().runTaskAsynchronously(CoreSpigot.getInstance(), () -> sendResourcePack(player, snkPlayer));

        if (isInMod) {
            ModeratorModManager.enableMod(snkPlayer, moderator, player);
        }

        if (snkPlayer.getPower() < RankList.MODERATOR.getPower()) {
            hideVanishedModerators(player);
        }

        if (StoreBar.INSTANCE != null) {
            StoreBar.INSTANCE.addPlayer(player);
        }
    }

    private static boolean isGameServer() {
        SnkServerType serverType = CoreSpigot.getInstance().getServerType();

        return serverType == SnkServerType.MAIN || serverType == SnkServerType.DEV;
    }

    /**
     * Hide the whole screen with a character of the resource pack.
     */
    private static void hideScreen(Player player) {
        Title.sendTitle(player, "☻", "", 0, 999999, 0);
    }

    /**
     * Show the rank of the player, or the rank of his nickname.
     *
     * @return false if the player has been kicked
     */
    private static boolean initRank(Player player, SnkPlayer snkPlayer) {
        Rank rank = CoreSpigot.getInstance().getRank();
        SnkNameablePlayer nameablePlayer = snkPlayer.isNickEnabled() ? snkPlayer.getNameablePlayer() : null;

        if (nameablePlayer == null) {
            rank.addEntry(snkPlayer.getRank(), player.getName());
            player.setScoreboard(rank.getScoreboard());
            player.setPlayerListName(
                    Lang.get("chat.player-list-name", "rank", snkPlayer.getRank().getPrefix(), "player", player.getName()));
            return true;
        }

        RankList nicknameRank = Ranks.fromPower(nameablePlayer.getNicknamePower());
        if (nicknameRank == null) {
            player.kickPlayer(Lang.get("login.invalid-rank"));
            return false;
        }

        player.setDisplayName(nameablePlayer.getNickname());
        rank.addEntry(nicknameRank, player.getDisplayName());
        rank.addEntry(nicknameRank, player.getName());
        player.setScoreboard(rank.getScoreboard());
        player.setPlayerListName(
                Lang.get("chat.player-list-name", "rank", nicknameRank.getPrefix(), "player", nameablePlayer.getNickname()));
        return true;
    }

    private static void chooseProfile(Player player) {
        player.teleport(new Location(Bukkit.getWorld("world"), -102.3, 67, -178.7, 0, 0));

        Bukkit.getScheduler().runTaskLater(CoreSpigot.getInstance(), () -> {
            hideScreen(player);
            new ChooseProfileInventory().openGui(player);
        }, 30);
    }

    /**
     * Moderators use a hidden profile, created the first time they join a game server in moderation mode.
     */
    private static void loadModeratorProfile(Player player, SnkPlayer snkPlayer) {
        NetworkPlayer networkPlayer = new NetworkPlayer(snkPlayer.getUUID());
        ProfileData profileData = networkPlayer.getProfiles();

        ProfileData.Profile profile =
                profileData.getProfiles().stream().filter(p -> p.getName().equals(ProfileData.MODERATOR_PROFILE)).findAny().orElse(null);

        if (profile == null) {
            profile = new ProfileData.Profile(UUID.randomUUID(), ProfileData.MODERATOR_PROFILE);
            profileData.add(profile);
            networkPlayer.saveProfiles(profileData);
        }

        snkPlayer.loadProfile(profileData.getProfiles().indexOf(profile));
        player.sendMessage(Lang.get("moderation.profile-selected"));
    }

    private static void hideVanishedModerators(Player player) {
        for (String name : NetworkModeratorManager.getRawMap().values()) {
            Player moderatorPlayer = Bukkit.getPlayer(name);
            if (moderatorPlayer == null) continue;

            SnkPlayerModerator moderator = SnkAPI.get().getModeratorManager().getModerator(name);
            if (moderator != null && moderator.isVanish()) {
                player.hidePlayer(moderatorPlayer);
            }
        }
    }

    /**
     * Send the resource pack matching the version of the player, once by session.
     */
    private void sendResourcePack(Player player, SnkPlayer snkPlayer) {
        String version = "1.17";
        try {
            version = Via.getAPI().getPlayerProtocolVersion(player.getUniqueId()).getName().split("-")[0];
        } catch (Exception ignore) {
            // ViaVersion is not installed: use the version of the server
        }

        player.sendMessage(Lang.get("pack.version", "version", version));
        if (redis.getList(LOADED_PACKS_LIST).contains(snkPlayer.getUUID().toString())) return;

        try (InputStream inputStream = new URL(NetworkConfig.API_URL + "/texture/signature?v=" + version).openStream()) {
            String json = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            PackSignature packSignature = new Gson().fromJson(json, PackSignature.class);

            player.setResourcePack(
                    NetworkConfig.RESOURCE_PACK_URL + "?v=" + version, HexFormat.of().parseHex(packSignature.getD().getSignature()));
        } catch (IOException ex) {
            player.sendMessage(Lang.get("pack.unreachable"));
            CoreSpigot.log(Level.WARNING, "Unable to read the signature of the resource pack: " + ex);
        }
    }

    /**
     * Continue once the resource pack is loaded, or warn the player if he refused it.
     *
     * @param e state of the resource pack
     */
    @EventHandler
    public void onTexture(PlayerResourcePackStatusEvent e) {
        Player player = e.getPlayer();

        if (e.getStatus() == PlayerResourcePackStatusEvent.Status.SUCCESSFULLY_LOADED) {
            SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());
            String uuid = snkPlayer.getUUID().toString();

            player.sendMessage(Lang.get("pack.success.message"));
            if (isGameServer()) {
                Title.sendTitle(player, Lang.get("pack.success.title-black-screen"), Lang.get("pack.success.subtitle"), 0, 40, 20);
            } else {
                Title.sendTitle(player, Lang.get("pack.success.title"), Lang.get("pack.success.subtitle"), 20, 40, 20);
            }
            if (!redis.getList(LOADED_PACKS_LIST).contains(uuid)) redis.getList(LOADED_PACKS_LIST).add(uuid);
        } else if (e.getStatus() == PlayerResourcePackStatusEvent.Status.ACCEPTED) {
            player.sendMessage(Lang.get("pack.loading.message"));
            Title.sendTitle(player, Lang.get("pack.loading.title"), Lang.get("pack.loading.subtitle"), 20, 300, 20);
        } else if (e.getStatus() == PlayerResourcePackStatusEvent.Status.DECLINED) {
            SnkPlayer snkPlayer = SnkPlayer.getPlayer(player.getName());
            if (!Boolean.parseBoolean(snkPlayer.getSetting(SnkPlayerSettings.PACK_WARNING).toString())) {
                return;
            }

            if (isGameServer()) {
                Title.sendTitle(player, Lang.get("pack.refused.title-black-screen"), Lang.get("pack.refused.subtitle"), 0, 40, 20);
            } else {
                Title.sendTitle(player, Lang.get("pack.refused.title"), Lang.get("pack.refused.subtitle"), 20, 40, 20);
            }
            player.sendMessage(" ");
            player.sendMessage(Lang.get("pack.refused.message"));
            player.sendMessage(Lang.get("pack.retry"));
            player.sendMessage(" ");
        } else if (e.getStatus() == PlayerResourcePackStatusEvent.Status.FAILED_DOWNLOAD) {
            player.sendMessage(" ");
            player.sendMessage(Lang.get("pack.failed.message"));
            player.sendMessage(Lang.get("pack.retry"));
            player.sendMessage(" ");
            Title.sendTitle(player, Lang.get("pack.failed.title"), Lang.get("pack.failed.subtitle"), 20, 40, 20);
        }
    }

    /**
     * Remove the player from the ranks of the list and from the bar of the booster. His data is saved by the proxy.
     *
     * @param e departure of the player
     */
    @EventHandler
    public void playerQuitEvent(PlayerQuitEvent e) {
        Player player = e.getPlayer();

        e.setQuitMessage(null);

        CoreSpigot.getInstance().getRank().removePlayer(player);

        if (StoreBar.INSTANCE != null) {
            StoreBar.INSTANCE.removePlayer(player);
        }
    }

    /**
     * Display the rank of the player in the chat.
     *
     * @param event message
     */
    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        SnkPlayer player = SnkPlayer.getPlayer(event.getPlayer().getName());
        if (player == null) return;

        RankList rank = player.getRank();
        String name = player.getName();
        boolean isNicked = false;

        SnkNameablePlayer nameablePlayer = player.isNickEnabled() ? player.getNameablePlayer() : null;
        if (nameablePlayer != null) {
            RankList nicknameRank = Ranks.fromPower(nameablePlayer.getNicknamePower());

            if (nicknameRank != null) {
                rank = nicknameRank;
                name = nameablePlayer.getNickname();
                isNicked = true;
            }
        }

        String displayName = rank.getPrefix() + name + rank.getSuffix();
        String message = Lang.get("chat.message", "color", rank.getChatSeparator(), "message", event.getMessage());

        if (!player.hasProfileLoaded()) {
            // The format is given to String#format: the symbol typed by the player must be escaped
            event.setFormat((displayName + message).replace("%", "%%"));
            return;
        }

        TextComponent component = new TextComponent(createArmyComponent(event.getPlayer()),
                createNameComponent(player, name, displayName, isNicked), new TextComponent(message));

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.spigot().sendMessage(component);
        }

        if (!isNicked) event.setMessage(component.toPlainText());
        event.setCancelled(true);
    }

    /**
     * Name of the player in the chat. His levels are shown when the mouse is over it.
     */
    private static TextComponent createNameComponent(SnkPlayer player, String name, String displayName, boolean isNicked) {
        int soldierLevel = player.getLevel(Jobs.SOLDIER);
        int farmerLevel = player.getLevel(Jobs.FARMER);
        int lumberJackLevel = player.getLevel(Jobs.LUMBERJACK);
        int minerLevel = player.getLevel(Jobs.MINER);
        int fisherLevel = player.getLevel(Jobs.FISHER);
        int totalLevel = soldierLevel + farmerLevel + minerLevel + lumberJackLevel + fisherLevel;

        // The squad would reveal the identity of a nicked player
        String squad = player.getScad().equals("none") || isNicked ? Lang.get("chat.hover.no-squad")
                                                                   : Lang.get("chat.hover.squad", "squad", player.getScad());

        TextComponent component = new TextComponent(displayName);
        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder(
                        Lang.get("chat.hover.player", "player", displayName, "squad", squad, "soldier", soldierLevel, "farmer", farmerLevel,
                                "miner", minerLevel, "lumberjack", lumberJackLevel, "fisher", fisherLevel, "total", totalLevel))
                        .create()));
        component.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/msg " + name));

        return component;
    }

    /**
     * Symbol of the army of the player, or an empty component.
     * The "army" metadata contains the name and the symbol of the army: name;symbol.
     */
    private static TextComponent createArmyComponent(Player player) {
        if (!player.hasMetadata("army")) return new TextComponent();

        String[] army = player.getMetadata("army").get(0).asString().split(";");

        TextComponent component = new TextComponent(army[1] + " ");
        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder(Lang.get("chat.hover.army", "army", army[0].replace("§l", ""))).create()));

        return component;
    }

    private static final List<String> BLOCKED_COMMANDS = Arrays.asList("/pl", "/plugins", "/spigot", "/spigot:spigot", "/bukkit:pl",
            "/bukkit:plugins", "/bungee", "/help", "/?", "/bukkit:help", "/bukkit:?", "/tell", "/me", "/minecraft:tell", "/minecraft:me",
            "/minecraft:help", "/version", "/ver", "/about", "/bukkit:about", "/say", "/icanhasbukkit", "/bukkit:ver", "/bukkit:version");

    /**
     * Block the hidden commands.
     *
     * @param event command typed by the player
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (isCommandBlocked(event.getMessage().toLowerCase(), event.getPlayer().isOp())) {
            event.getPlayer().sendMessage(Lang.get("chat.blocked-command"));
            event.setCancelled(true);
        }
    }

    private static boolean isCommandBlocked(String message, boolean isOp) {
        if ((message.contains("/minecraft") || message.contains("/spigot")) && !isOp) return true;
        // Commands of the network which contain "/me"
        if (message.equals("/menu") || message.equals("/merci")) return false;

        return BLOCKED_COMMANDS.stream().anyMatch(message::contains);
    }

    /**
     * Let the moderators join when the server is full.
     *
     * @param event connection to the server
     */
    @EventHandler
    public void onPlayerLoginEvent(PlayerLoginEvent event) {
        if (event.getResult() != PlayerLoginEvent.Result.KICK_FULL) return;

        // Moderators can always join a full server
        SnkPlayer snkPlayer = SnkPlayer.getPlayer(event.getPlayer().getName());
        if (snkPlayer != null && snkPlayer.getPower() >= RankList.MODERATOR.getPower()) {
            event.allow();
        }
    }

    /**
     * Give the real number of slots.
     *
     * @param event request of the number of players
     */
    @EventHandler
    public void onPing(ServerListPingEvent event) {
        event.setMaxPlayers(CoreSpigot.getInstance().getServerLimit());
    }
}
