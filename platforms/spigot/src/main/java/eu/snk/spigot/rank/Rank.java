/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.rank;

import eu.snk.api.rank.RankList;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.Objects;

/** Sorts the players by rank in the list of the players, with one team for each rank. */
public final class Rank {
    private Scoreboard scoreboard;
    private final Plugin plugin;

    /**
     * Create the order.
     *
     * @param plugin plugin which owns it
     */
    public Rank(Plugin plugin) {
        this.plugin = plugin;
    }

    /** {@return the scoreboard which contains the teams} */
    public Scoreboard getScoreboard() {
        return scoreboard;
    }

    /** {@return the plugin which owns the order} */
    public Plugin getPlugin() {
        return plugin;
    }

    /**
     * Change the scoreboard.
     *
     * @param scoreboard new scoreboard
     */
    public void setScoreboard(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    /** Create the team of each rank. */
    public void initScoreboard() {
        if (scoreboard != null) throw new UnsupportedOperationException("Scoreboard is already init");

        scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();

        for (RankList rankList : RankList.values()) {
            Team team = scoreboard.registerNewTeam(getFormatName(rankList));
            team.setPrefix(rankList.getPrefix());
            team.setSuffix(rankList.getSuffix());
        }
    }

    /**
     * Team which shows the prefix of a rank above the players.
     *
     * @param rankList rank to read
     * @return the team of this rank
     */
    public Team getTeam(RankList rankList) {
        return Objects.requireNonNull(scoreboard.getTeam(getFormatName(rankList)));
    }

    /**
     * Add a player to the team of his rank.
     *
     * @param rankList rank of the player
     * @param entry name of the player
     */
    public void addEntry(RankList rankList, String entry) {
        getTeam(rankList).addEntry(entry);
    }

    /**
     * Remove the player from every team, under his real name and his nickname.
     *
     * @param player player who leaves
     */
    public void removePlayer(Player player) {
        for (RankList rankList : RankList.values()) {
            Team team = getTeam(rankList);

            team.removeEntry(player.getName());
            team.removeEntry(player.getDisplayName());
        }
    }

    /**
     * Find the name of the team of a rank.
     *
     * @param rankList rank to read
     * @return the name, which gives the order of the teams
     */
    public static String getFormatName(RankList rankList) {
        return rankList.getShortName();
    }
}
