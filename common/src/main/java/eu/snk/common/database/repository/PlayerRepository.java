/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.repository;

import eu.snk.api.manager.sql.SQLManager;
import eu.snk.api.manager.sql.templates.SQLPlaceHolder;
import eu.snk.api.manager.sql.templates.SQLPlaceHolders;
import eu.snk.api.manager.sql.templates.models.DefaultsHolders;
import eu.snk.api.scheduler.Scheduler;
import eu.snk.common.database.Database;
import eu.snk.common.database.model.JobTemplate;
import eu.snk.common.database.model.ModeratorTemplate;
import eu.snk.common.database.model.NameablePlayerTemplate;
import eu.snk.common.database.model.PlayerDataTemplate;
import eu.snk.common.database.model.PlayerTemplate;
import eu.snk.common.database.model.WalletTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Requests about the players: account, money, game profiles, nickname and moderator state.
 *
 * <p>A player has one row in {@code members} and {@code members_wallet}, and one row in {@code members_data} and {@code members_job}
 * for each game profile.
 */
public class PlayerRepository {
    /**
     * {@return the player, if he has already joined the network}
     *
     * @param uuid unique id of the player
     */
    public Optional<PlayerTemplate> findByUuid(UUID uuid) {
        return players().find(uuid);
    }

    /**
     * {@return the player, if he has already joined the network}
     *
     * @param name name of the player
     */
    public Optional<PlayerTemplate> findByName(String name) {
        return players().findFirst("WHERE member_name = ?", name);
    }

    /**
     * Find the owner of a game profile. The profiles are stored as JSON, so the whole table is read: do not use it often.
     *
     * @param profileId id of the game profile
     * @return the owner of the profile
     */
    public Optional<PlayerTemplate> findByProfile(UUID profileId) {
        return players().findFirst("WHERE member_profiles LIKE ?", "%" + profileId + "%");
    }

    /**
     * Find a player, or create his account on his first connection.
     *
     * @param uuid unique id of the player
     * @param name current name of the player
     * @return the player
     */
    public PlayerTemplate findOrCreate(UUID uuid, String name) {
        Map<SQLPlaceHolders, Object> values = new HashMap<>();
        values.put(DefaultsHolders.PLAYER_UUID, uuid.toString());
        values.put(DefaultsHolders.PLAYER_NAME, name);

        return Database.table(PlayerTemplate.class, new SQLPlaceHolder(values)).findOrCreate();
    }

    /**
     * {@return the name of the player, if he has already joined the network}
     *
     * @param uuid unique id of the player
     */
    public Optional<String> findName(UUID uuid) {
        String name = Database.connection()
                              .query("SELECT member_name FROM members WHERE member_uuid = ?", uuid)
                              .getColumn("member_name")
                              .getString();

        return Optional.ofNullable(name);
    }

    /**
     * Same as {@link #findName(UUID)}, on another thread.
     *
     * @param uuid unique id of the player
     * @return the future name
     */
    public CompletableFuture<Optional<String>> findNameAsync(UUID uuid) {
        return Scheduler.supply(() -> findName(uuid));
    }

    /**
     * Find the accounts which use the same IP address, in the table of the SwiftLogin plugin.
     *
     * @param address IP address
     * @return the names of the players
     */
    public List<String> findNamesByAddress(String address) {
        return Database.connection().queryList(
                "SELECT recentName FROM swiftlogin_profiles WHERE recentAddress = ?", row -> row.getString("recentName"), address);
    }

    /**
     * {@return his money, created if needed}
     *
     * @param uuid unique id of the player
     */
    public WalletTemplate findWallet(UUID uuid) {
        return Database.<WalletTemplate, UUID>table(WalletTemplate.class).findOrCreate(uuid);
    }

    /**
     * {@return the progress of the profile, created if needed}
     *
     * @param profileId id of the game profile
     */
    public PlayerDataTemplate findProfileData(UUID profileId) {
        return Database.<PlayerDataTemplate, UUID>table(PlayerDataTemplate.class).findOrCreate(profileId);
    }

    /**
     * {@return the jobs of the profile, created if needed}
     *
     * @param profileId id of the game profile
     */
    public JobTemplate findJobs(UUID profileId) {
        return Database.<JobTemplate, UUID>table(JobTemplate.class).findOrCreate(profileId);
    }

    /**
     * {@return his nickname, created if needed}
     *
     * @param uuid unique id of the player
     */
    public NameablePlayerTemplate findNickname(UUID uuid) {
        return Database.<NameablePlayerTemplate, UUID>table(NameablePlayerTemplate.class).findOrCreate(uuid);
    }

    /**
     * {@return his moderator state, created if needed}
     *
     * @param uuid unique id of the player
     */
    public ModeratorTemplate findModerator(UUID uuid) {
        SQLPlaceHolder values = new SQLPlaceHolder(DefaultsHolders.PLAYER_UUID, uuid.toString());

        return Database.table(ModeratorTemplate.class, values).findOrCreate();
    }

    private static SQLManager<PlayerTemplate, UUID> players() {
        return Database.table(PlayerTemplate.class);
    }
}
