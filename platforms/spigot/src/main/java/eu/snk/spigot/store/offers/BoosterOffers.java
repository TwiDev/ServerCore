/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store.offers;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.api.utils.NetworkBoost;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.spigot.store.StoreBar;
import eu.snk.spigot.store.StoreOffer;
import eu.snk.spigot.store.StoreOfferType;
import eu.snk.spigot.store.StoreTags;
import eu.snk.spigot.util.Toasts;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Boosters: every player of the server earns more for some time. Only one can be active on a server. */
public class BoosterOffers extends StoreOffer {
    /** Booster active on this server, or null. */
    public static ActualBooster ACTUAL_BOOSTER = null;

    private final StoreBooster storeBooster;

    /**
     * Create the offer.
     *
     * @param storeBooster booster to sell
     */
    public BoosterOffers(StoreBooster storeBooster) {
        super(StoreOfferType.BOOSTER, storeBooster.toString().toLowerCase(),
                Lang.get("store.offers.booster.name", "booster", storeBooster.getDisplayName()),
                Lang.get("store.offers.booster.description", "minutes", storeBooster.getTime()),
                (storeBooster == StoreBooster.FREE_DUNGEON_BOOSTER) ? new CustomItemStack(Material.FIREWORK_STAR)
                                                                    : new CustomItemStack(Material.EXPERIENCE_BOTTLE),
                storeBooster.getPrice(), (storeBooster == StoreBooster.SOLDIER_BOOSTER_2) ? StoreTags.FAMOUS : null);

        this.storeBooster = storeBooster;
    }

    @Override
    public boolean onPreBought(Player player, SnkPlayer snkPlayer) {
        return true;
    }

    @Override
    public void onBought(Player player, SnkPlayer snkPlayer) {}

    @Override
    public boolean onActive(Player player, SnkPlayer snkPlayer) {
        player.closeInventory();

        if (ACTUAL_BOOSTER != null) {
            player.sendMessage(Lang.get("booster.already-active"));
            return false;
        }

        storeBooster.setActualBoost(storeBooster.getBoost());
        ACTUAL_BOOSTER = new ActualBooster(player.getName(), SnkAPI.get().getServerName(), player.getUniqueId(), storeBooster,
                System.currentTimeMillis() + storeBooster.getTime() * 60L * 1000L, new ArrayList<>());
        SnkAPI.get().setNetworkBoost(storeBooster.getNetworkBoost());

        Bukkit.broadcastMessage(Lang.get("booster.launched", "player", player.getName(), "booster", storeBooster.getDisplayName()));
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            TextComponent textComponent = new TextComponent(Lang.get("booster.thanks.hint"));
            textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/merci"));
            textComponent.setHoverEvent(
                    new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(Lang.get("booster.thanks.hint-hover")).create()));
            onlinePlayer.spigot().sendMessage(textComponent);

            onlinePlayer.playSound(onlinePlayer.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1, 1);

            Toasts.send(onlinePlayer, "experience_bottle", Lang.get("booster.toast", "booster", storeBooster.getDisplayName()),
                    Lang.get("notification.title"));
        }

        new StoreBar(Bukkit.getOnlinePlayers().stream().toList());

        Redis.publishJson(RedisTopics.SERVER_BOOSTERS, ACTUAL_BOOSTER);

        return true;
    }

    /** Active booster. This object is also sent to the other servers. */
    public static class ActualBooster {
        private final String author;
        private final String serverName;
        private final UUID authorUUID;
        private final StoreBooster storeBooster;
        private final long expiredTime;
        private final List<UUID> thankedPlayers;

        /**
         * Create an active booster.
         *
         * @param author name of the player who started it
         * @param serverName name of the server
         * @param authorUUID unique id of the player who started it
         * @param storeBooster booster
         * @param expiredTime end timestamp, in milliseconds
         * @param thankedPlayers players who have already thanked him
         */
        public ActualBooster(
                String author, String serverName, UUID authorUUID, StoreBooster storeBooster, long expiredTime, List<UUID> thankedPlayers) {
            this.author = author;
            this.serverName = serverName;
            this.authorUUID = authorUUID;
            this.storeBooster = storeBooster;
            this.expiredTime = expiredTime;
            this.thankedPlayers = thankedPlayers;
        }

        /** {@return the name of the player who started it} */
        public String getAuthor() {
            return author;
        }

        /** {@return the name of the server} */
        public String getServerName() {
            return serverName;
        }

        /** {@return the unique id of the player who started it} */
        public UUID getAuthorUUID() {
            return authorUUID;
        }

        /** {@return the booster} */
        public StoreBooster getStoreBooster() {
            return storeBooster;
        }

        /** {@return the end timestamp, in milliseconds} */
        public long getExpiredTime() {
            return expiredTime;
        }

        /** {@return the unique ids of the players who have already thanked him} */
        public List<UUID> getThankedPlayers() {
            return thankedPlayers;
        }
    }

    /** Boosters of the store. */
    @Getter
    @AllArgsConstructor
    public enum StoreBooster implements OfferEnum {
        /** Twice as much soldier experience for 30 minutes. */
        SOLDIER_BOOSTER_2(NetworkBoost.SOLDIER_BOOSTER_2, Lang.get("store.boosters.soldier-booster-2"), 2, 30, 2, 349, 0),
        /** Twice as much job experience for 30 minutes. */
        JOBS_BOOSTER_2(NetworkBoost.JOBS_BOOSTER_2, Lang.get("store.boosters.jobs-booster-2"), 2, 30, 2, 249, 0),
        /** 50% more soldier experience for two days. It is not displayed in the store. */
        OPEN_BOOSTER_1_5(NetworkBoost.OPEN_BOOSTER_1_5, Lang.get("store.boosters.open-booster-1-5"), 1, 48 * 60, 1.5, 99999, 0),

        /** Free dungeons for 45 minutes. */
        FREE_DUNGEON_BOOSTER(NetworkBoost.FREE_DUNGEON_BOOSTER, Lang.get("store.boosters.free-dungeon-booster"), 1, 45, 100, 299, 0);

        /** Effect of the booster. */
        private final NetworkBoost networkBoost;
        /** Name displayed to the players. */
        private final String displayName;
        /** Level of the booster, and duration in minutes. */
        private final int level, time;
        /** Multiplier. */
        private final double boost;
        /** Price in Titan Coins. */
        private final int price;

        /** Multiplier applied now. */
        private double actualBoost;

        /**
         * Change the multiplier applied now.
         *
         * @param actualBoost new multiplier
         */
        public void setActualBoost(double actualBoost) {
            this.actualBoost = actualBoost;
        }

        @Override
        public CustomItemStack getIcon() {
            return new CustomItemStack(Material.EXPERIENCE_BOTTLE);
        }

        @Override
        public StoreOffer getOffer() {
            return new BoosterOffers(this);
        }
    }
}
