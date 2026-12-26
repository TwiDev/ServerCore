/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.store;

import com.fasterxml.uuid.Generators;
import com.fasterxml.uuid.impl.TimeBasedGenerator;
import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkOfflinePlayer;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.rank.RankList;
import eu.snk.common.utils.NetworkConfig;

import java.util.logging.Logger;

/**
 * Delivers the purchases of the online store, from the proxy or from a game server.
 * <p>
 * Syntax: {@code <key> <type> <player> <value> [duration]}.
 */
public class StoreDelivery {
    /** Titan Coins given when the player already owns the cosmetic he bought. */
    private static final int COSMETIC_REFUND = 300;

    private static final String MESSAGE_PREFIX = Lang.get("store.delivery.prefix");

    private static final TimeBasedGenerator TIME_BASED_GENERATOR = Generators.timeBasedGenerator();

    private final Logger logger;

    /**
     * Prepare the deliveries.
     *
     * @param logger logger which keeps a trace of each purchase
     */
    public StoreDelivery(Logger logger) {
        this.logger = logger;
    }

    /**
     * Deliver a purchase.
     *
     * @param author name of the command sender, for the logs
     * @param args arguments of the command
     * @return false if the delivery has been refused
     * @throws IllegalArgumentException if the rank or a number cannot be read
     */
    public boolean deliver(String author, String[] args) {
        if (args.length < 4) return false;
        if (NetworkConfig.STORE_KEY == null || !NetworkConfig.STORE_KEY.equals(args[0])) return false;

        String player = args[2];
        String value = args[3];

        switch (args[1]) {
            case "subscription":
                return args.length == 5 && deliverRank(author, player, RankList.valueOf(value), Integer.parseInt(args[4]));
            case "solde":
                return args.length == 4 && deliverCoins(author, player, Integer.parseInt(value));
            case "object":
                return args.length == 4 && deliverObject(author, player, value);
            case "cosmetic":
                return args.length == 4 && deliverCosmetic(author, player, value);
            default:
                return false;
        }
    }

    /**
     * @param duration duration of the rank in seconds, or 0 if it is permanent
     */
    private boolean deliverRank(String author, String playerName, RankList rank, int duration) {
        if (rank.getPower() > RankList.SUBSCRIBER.getPower()) return false;

        SnkOfflinePlayer player = SnkAPI.get().getPlayerManager().getOfflinePlayer(playerName);
        if (player == null || !player.isExists()) return false;

        if (player.getRank().getPower() >= rank.getPower()) {
            int refund = getRankRefund(rank);

            player.setSolde(player.getSolde() + refund);
            sendMessage(player, Lang.get("store.delivery.already-owned", "amount", refund));
        } else {
            if (duration > 0) player.setRankExpiration(System.currentTimeMillis() + duration * 1000L);
            player.setPower(rank.getPower());
        }

        logger.info(
                String.format("Player %s has been subscribed to the rank %s for %s by %s.", playerName, rank.getPower(), duration, author));
        sendThanks(player);

        return true;
    }

    private static int getRankRefund(RankList rank) {
        if (rank.getPower() >= RankList.SUBSCRIBER.getPower()) return 1299;
        if (rank.getPower() >= RankList.PREMIUM.getPower()) return 999;
        if (rank.getPower() >= RankList.SUPPORT.getPower()) return 599;

        return 0;
    }

    private boolean deliverCoins(String author, String playerName, int amount) {
        SnkOfflinePlayer player = SnkAPI.get().getPlayerManager().getOfflinePlayer(playerName);
        if (player == null || !player.isExists()) return false;

        player.setSolde(player.getSolde() + amount);

        logger.info(String.format("Player %s has been added %s credit to the solde by %s.", playerName, amount, author));
        sendThanks(player);

        return true;
    }

    private boolean deliverObject(String author, String playerName, String object) {
        SnkPlayer player = SnkAPI.get().getPlayerManager().getPlayer(playerName);
        if (player == null || !player.isExists()) return false;

        addPurchase(player, object);

        logger.info(String.format("Player %s has been added a object %s by %s.", playerName, object, author));
        sendThanks(player);

        return true;
    }

    private boolean deliverCosmetic(String author, String playerName, String cosmetic) {
        SnkPlayer player = SnkAPI.get().getPlayerManager().getPlayer(playerName);
        if (player == null || !player.isExists()) return false;

        if (player.getStoreData().keySet().stream().anyMatch(purchase -> purchase.startsWith(cosmetic))) {
            player.setSolde(player.getSolde() + COSMETIC_REFUND);
            sendMessage(player, Lang.get("store.delivery.cosmetic-already-owned", "amount", COSMETIC_REFUND));
        } else {
            addPurchase(player, cosmetic);
        }

        logger.info(String.format("Player %s has been added a cosmetic %s by %s.", playerName, cosmetic, author));
        sendThanks(player);

        return true;
    }

    /**
     * Purchases are stored as "name£time based uuid", so their date can be read from the uuid.
     */
    private static void addPurchase(SnkPlayer player, String name) {
        player.setStoreData(name + "£" + TIME_BASED_GENERATOR.generate(), true);
    }

    private static void sendThanks(SnkOfflinePlayer player) {
        sendMessage(player, Lang.get("store.delivery.thanks"));
    }

    private static void sendMessage(SnkOfflinePlayer player, String message) {
        if (player instanceof SnkPlayer) {
            ((SnkPlayer) player).sendMessage(MESSAGE_PREFIX + message);
        }
    }
}
