/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.spigot.CoreSpigot;
import eu.snk.spigot.store.offers.BoosterOffers;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** Bar displayed at the top of the screen while a booster is active. */
@Getter
public class StoreBar {
    /** Bar displayed now, or null. */
    public static StoreBar INSTANCE;

    private static final List<Player> bars = new ArrayList<>();

    /** {@return the players who see the bar} */
    public static List<Player> getBars() {
        return bars;
    }

    /** Task which updates the bar. */
    private final int taskId;
    /** Plugin which displays the bar. */
    private final CoreSpigot plugin;
    /** Bukkit bar. */
    private final BossBar bar;

    /** If the bar is still updated. */
    private boolean isUpdated = true;

    /**
     * Show the bar.
     *
     * @param players players who see it
     */
    public StoreBar(List<? extends Player> players) {
        this.plugin = CoreSpigot.getInstance();
        bars.clear();

        INSTANCE = this;

        BoosterOffers.ActualBooster booster = BoosterOffers.ACTUAL_BOOSTER;

        this.bar = Bukkit.createBossBar(createTitle(booster), BarColor.BLUE, BarStyle.SOLID);
        this.bar.setVisible(true);
        players.forEach(this.bar::addPlayer);

        this.taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, () -> {
            if (BoosterOffers.ACTUAL_BOOSTER == null || System.currentTimeMillis() >= booster.getExpiredTime()) {
                destroy();
                return;
            }

            this.bar.setTitle(createTitle(booster));
        }, 0, 15);
    }

    private static String createTitle(BoosterOffers.ActualBooster booster) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(booster.getExpiredTime() - System.currentTimeMillis());

        return Lang.get("booster.bar", "booster", booster.getStoreBooster().getDisplayName(), "minutes", minutes);
    }

    /**
     * Show the bar to a player.
     *
     * @param player player who joins the server
     */
    public void addPlayer(Player player) {
        bars.add(player);
        bar.addPlayer(player);
    }

    /**
     * Hide the bar from a player.
     *
     * @param player player who leaves the server
     */
    public void removePlayer(Player player) {
        bars.remove(player);
        bar.removePlayer(player);
    }

    /** Remove the bar. */
    public void destroy() {
        this.bar.removeAll();

        Bukkit.broadcastMessage(Lang.get("booster.expired"));

        Bukkit.getScheduler().cancelTask(taskId);

        bars.clear();

        BoosterOffers.ACTUAL_BOOSTER = null;
        SnkAPI.get().setNetworkBoost(null);

        INSTANCE = null;
    }
}
