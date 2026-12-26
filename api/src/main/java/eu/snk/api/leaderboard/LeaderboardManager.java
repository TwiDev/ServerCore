/*
 * Copyright (c) 2025. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.leaderboard;

import com.mojang.datafixers.util.Pair;
import eu.snk.api.players.data.Jobs;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Ranks the players. Each entry contains the unique id of the player and his score. */
public interface LeaderboardManager {
    /**
     * Rank the players by number of killed titans.
     *
     * @param limit maximum number of players
     * @return the future ranking, best player first
     */
    CompletableFuture<List<Pair<UUID, Integer>>> getTitansLeaderBoard(int limit);

    /**
     * Rank the players by number of opened chests.
     *
     * @param limit maximum number of players
     * @return the future ranking, best player first
     */
    CompletableFuture<List<Pair<UUID, Integer>>> getChestsLeaderBoard(int limit);

    /**
     * Rank the players by level in a job.
     *
     * @param limit maximum number of players
     * @param jobs job to compare
     * @return the future ranking, best player first
     */
    CompletableFuture<List<Pair<UUID, Integer>>> getJobsLeaderBoard(int limit, Jobs jobs);
}
