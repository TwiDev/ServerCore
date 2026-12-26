/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store.offers;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.spigot.store.StoreOffer;
import eu.snk.spigot.store.StoreOfferType;
import eu.snk.spigot.store.StoreTags;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.concurrent.TimeUnit;

/** Ranks of the store, for a month or for life. */
public class RankOffers extends StoreOffer {
    private final StoreRanks storeRanks;

    /**
     * Create the offer.
     *
     * @param storeRanks rank to sell
     */
    public RankOffers(StoreRanks storeRanks) {
        super(StoreOfferType.RANK, storeRanks.toString().toLowerCase(), storeRanks.getPrefix() + storeRanks.getDisplayName(),
                Lang.get("store.offers.rank.description", "duration",
                        storeRanks.getDuration() != -1
                                ? (storeRanks.getDuration() == 30 ? Lang.get("store.offers.rank.one-month")
                                                                  : Lang.get("store.offers.rank.days", "days", storeRanks.getDuration()))
                                : Lang.get("store.offers.rank.life")),
                storeRanks.getIcon(), storeRanks.getPrice(), (storeRanks == StoreRanks.SUBSCRIBER) ? StoreTags.FAMOUS : null);

        this.storeRanks = storeRanks;
    }

    @Override
    public boolean onPreBought(Player player, SnkPlayer snkPlayer) {
        if (snkPlayer.getRank().getPower() >= storeRanks.getRankList().getPower()) {
            player.closeInventory();
            player.sendMessage(Lang.get("store.offers.rank.already-owned"));

            return false;
        } else {
            return true;
        }
    }

    @Override
    public void onBought(Player player, SnkPlayer snkPlayer) {
        boolean isTemporary = storeRanks.getDuration() > 0;

        snkPlayer.setRankExpiration(isTemporary ? System.currentTimeMillis() + TimeUnit.DAYS.toMillis(storeRanks.getDuration()) : 0);
        snkPlayer.setPower(storeRanks.getRankList().getPower());

        player.sendMessage(Lang.get("store.offers.rank.reconnect"));
    }

    @Override
    public boolean onActive(Player player, SnkPlayer snkPlayer) {
        return true;
    }

    /** Advantages of the support rank. */
    public static final String SUPPORT_ADVANTAGES =
            Lang.get("store.advantages.support.description", "rank-prefix", RankList.SUPPORT.getPrefix());

    /** Advantages of the premium rank. */
    public static final String PREMIUM_ADVANTAGES =
            Lang.get("store.advantages.premium.description", "rank-prefix", RankList.PREMIUM.getPrefix());

    /** Advantages of the subscriber rank. */
    public static final String SUBSCRIBER_ADVANTAGES =
            Lang.get("store.advantages.subscriber.description", "rank-prefix", RankList.SUBSCRIBER.getPrefix());

    /** Ranks of the store. */
    @Getter
    @AllArgsConstructor
    public enum StoreRanks implements OfferEnum {
        /** Support rank for 30 days. */
        SUPPORT(RankList.SUPPORT, Lang.get("store.ranks.support.color"), SUPPORT_ADVANTAGES, Lang.get("store.ranks.support.name"), 599, 30,
                new CustomItemStack(Material.BRICK)),
        /** Premium rank for 30 days. */
        PREMIUM(RankList.PREMIUM, Lang.get("store.ranks.premium.color"), PREMIUM_ADVANTAGES, Lang.get("store.ranks.premium.name"), 999, 30,
                new CustomItemStack(Material.IRON_INGOT)),
        /** Subscriber rank for 30 days. */
        SUBSCRIBER(RankList.SUBSCRIBER, Lang.get("store.ranks.subscriber.color"), SUBSCRIBER_ADVANTAGES,
                Lang.get("store.ranks.subscriber.name"), 1299, 30, new CustomItemStack(Material.GOLD_INGOT)),

        /** Support rank for life. */
        LIFE_TIME_SUPPORT(RankList.SUPPORT, Lang.get("store.ranks.life-time-support.color"), SUPPORT_ADVANTAGES,
                Lang.get("store.ranks.life-time-support.name"), 5999, -1, new CustomItemStack(Material.BRICK).setGlow()),
        /** Premium rank for life. */
        LIFE_TIME_PREMIUM(RankList.PREMIUM, Lang.get("store.ranks.life-time-premium.color"), PREMIUM_ADVANTAGES,
                Lang.get("store.ranks.life-time-premium.name"), 9999, -1, new CustomItemStack(Material.IRON_INGOT).setGlow()),
        /** Subscriber rank for life. */
        LIFE_TIME_SUBSCRIBER(RankList.SUBSCRIBER, Lang.get("store.ranks.life-time-subscriber.color"), SUBSCRIBER_ADVANTAGES,
                Lang.get("store.ranks.life-time-subscriber.name"), 14999, -1, new CustomItemStack(Material.GOLD_INGOT).setGlow());

        /** Rank given to the player. */
        final RankList rankList;
        /** Color, description and name displayed to the players. */
        final String prefix, advantages, displayName;
        /** Price in Titan Coins. */
        final int price;
        /** Duration in days, -1 for life. */
        final int duration;
        /** Item displayed in the store. */
        final CustomItemStack icon;

        @Override
        public StoreOffer getOffer() {
            return new RankOffers(this);
        }

        @Override
        public CustomItemStack getIcon() {
            return icon;
        }
    }
}
