/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.players;

import ch.twidev.swiftlogin.api.SwiftLogin;
import eu.snk.api.SnkAPI;
import eu.snk.api.moderators.Sanction;
import eu.snk.api.moderators.SanctionType;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.data.Jobs;
import eu.snk.api.players.data.jobs.JobData;
import eu.snk.api.players.data.quests.QuestsDataKey;
import eu.snk.api.players.util.DisconnectReason;
import net.md_5.bungee.api.chat.TextComponent;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Player connected to the network, on any server.
 *
 * <p>His data is in Redis: a change is visible at once on every server. It is saved in the database when he leaves.
 *
 * <p>A player has one account and several game profiles. The rank, the friends and the money belong to the account. The jobs, the
 * quests and the recipes belong to the profile currently used, and need {@link #hasProfileLoaded()}.
 */
public abstract class SnkPlayer extends SnkOfflinePlayer {
    /**
     * Find a connected player.
     *
     * @param name name of the player
     * @return the player, or null if he is not connected
     */
    public static SnkPlayer getPlayer(String name) {
        return SnkAPI.get().getPlayerManager().getPlayer(name);
    }

    /**
     * Find a connected player.
     *
     * @param uuid unique id of the player
     * @return the player, or null if he is not connected
     */
    public static SnkPlayer getPlayer(UUID uuid) {
        return SnkAPI.get().getPlayerManager().getPlayer(uuid);
    }

    /**
     * Use the data already loaded in Redis.
     *
     * @param uuid unique id of the player
     */
    public abstract void initPlayer(UUID uuid);

    /**
     * Load the player when he joins the network.
     *
     * @param swiftLogin plugin which checked the identity of the player
     * @param name name of the player
     */
    public abstract void initPlayer(SwiftLogin<?> swiftLogin, String name);

    /** Tell the network that the player has left, so his data is saved. */
    public abstract void disconnectPlayer();

    /** {@return if the player is still on the login server} */
    public abstract boolean isLogin();

    /** {@return the id of the game profile currently used} */
    public abstract UUID getProfileUUID();

    /** {@return the name of the game profile currently used, or null} */
    public abstract String getProfileName();

    /** Save the game profile currently used and remove it from Redis. */
    public abstract void clearProfile();

    /**
     * Remember that a squad has invited the player. The invitation expires after 30 seconds.
     *
     * @param name name of the squad
     */
    public abstract void setWaitingSquad(String name);

    /** {@return the name of the squad which has invited the player, or {@code none}} */
    public abstract String getWaitingSquad();

    /**
     * Load a game profile into Redis.
     *
     * @param id position of the profile in the list
     */
    public abstract void loadProfile(int id);

    /** {@return if the player has chosen a game profile} */
    public abstract boolean hasProfileLoaded();

    /** Ask the game server to open the choice of the profiles. */
    public void switchProfile() {
        this.switchProfile(0);
    }

    /**
     * Ask the game server to open the choice of the profiles.
     *
     * @param statusCode reserved for later use
     */
    public abstract void switchProfile(int statusCode);

    /**
     * Read the progress of a job.
     *
     * @param jobs job to read
     * @return the progress, or null if it is not available
     */
    public abstract JobData getJob(Jobs jobs);

    /**
     * Read a setting.
     *
     * @param setting name of the setting
     * @return the value, or null
     */
    public abstract Object getSetting(String setting);

    /**
     * Change a setting.
     *
     * @param setting name of the setting
     * @param value new value
     */
    public abstract void setSetting(String setting, Object value);

    /**
     * Read a setting.
     *
     * @param setting setting to read
     * @return the value, or null
     */
    public abstract Object getSetting(SnkPlayerSettings setting);

    /**
     * Change a setting.
     *
     * @param setting setting to change
     * @param value new value
     */
    public abstract void setSetting(SnkPlayerSettings setting, Object value);

    /**
     * Read the state of a quest.
     *
     * @param questsDataKey key of the quest
     * @return the value, or null
     */
    public abstract Object getQuestData(QuestsDataKey questsDataKey);

    /**
     * Change the state of a quest.
     *
     * @param questsDataKey key of the quest
     * @param value new value
     */
    public abstract void setQuestData(QuestsDataKey questsDataKey, Object value);

    /**
     * Forget the state of a quest.
     *
     * @param questsDataKey key of the quest
     */
    public abstract void delQuestData(QuestsDataKey questsDataKey);

    /**
     * Check if a quest has a state.
     *
     * @param questDataKey key of the quest
     * @return if the quest has a value
     */
    public abstract boolean isQuestDataExists(QuestsDataKey questDataKey);

    /**
     * Read the state of a quest.
     *
     * @param questsDataKey name of the key
     * @return the value, or null
     */
    public abstract Object getQuestData(String questsDataKey);

    /**
     * Change the state of a quest.
     *
     * @param questsDataKey name of the key
     * @param value new value
     */
    public abstract void setQuestData(String questsDataKey, Object value);

    /**
     * Forget the state of a quest.
     *
     * @param questsDataKey name of the key
     */
    public abstract void delQuestData(String questsDataKey);

    /**
     * Check if a quest has a state.
     *
     * @param questDataKey name of the key
     * @return if the quest has a value
     */
    public abstract boolean isQuestDataExists(String questDataKey);

    /** {@return the items bought in the store} */
    public abstract Map<String, Object> getStoreData();

    /**
     * Search the items bought in the store.
     *
     * @param contains text contained in the keys
     * @return the matching items
     */
    public abstract Map<String, Object> getStoreData(String contains);

    /**
     * Check if the player owns an item of the store.
     *
     * @param storeData key of the item
     * @return if the item exists
     */
    public abstract boolean isStoreDataExists(String storeData);

    /**
     * Add an item bought in the store.
     *
     * @param storeData key of the item
     * @param value description of the item
     */
    public abstract void setStoreData(String storeData, Object value);

    /**
     * Remove an item bought in the store.
     *
     * @param storeData key of the item
     */
    public abstract void delStoreData(String storeData);

    /** {@return the state of every quest} */
    public abstract Map<Object, Object> getQuestsData();

    /**
     * Search the state of the quests.
     *
     * @param contains text contained in the keys
     * @return the matching quests
     */
    public abstract Map<Object, Object> getQuestsData(String contains);

    /** {@return the areas already discovered} */
    public abstract List<String> getAreas();

    /**
     * Replace the areas already discovered.
     *
     * @param areas names of the areas
     */
    public abstract void setAreas(List<String> areas);

    /**
     * Add an area to the ones already discovered.
     *
     * @param s name of the area
     */
    public abstract void findArea(String s);

    /**
     * Read the level of a job.
     *
     * @param jobs job to read
     * @return the level
     */
    public abstract int getLevel(Jobs jobs);

    /**
     * Read the experience of a job.
     *
     * @param jobs job to read
     * @return the experience
     */
    public abstract int getProgression(Jobs jobs);

    /**
     * Change the level of a job.
     *
     * @param jobs job to change
     * @param integer new level
     */
    public abstract void setLevel(Jobs jobs, Integer integer);

    /**
     * Change the experience of a job.
     *
     * @param jobs job to change
     * @param integer new experience
     */
    public abstract void setProgression(Jobs jobs, Integer integer);

    /**
     * Add one level to a job.
     *
     * @param jobs job to change
     */
    public abstract void addLevel(Jobs jobs);

    /**
     * Add experience to a job.
     *
     * @param jobs job to change
     * @param integer experience to add
     */
    public abstract void addProgression(Jobs jobs, Integer integer);

    /** {@return the recipes already unlocked} */
    public abstract List<String> getRecipes();

    /**
     * Replace the recipes already unlocked.
     *
     * @param recipes names of the recipes
     */
    public abstract void setRecipes(List<String> recipes);

    /**
     * Unlock a recipe.
     *
     * @param recipe name of the recipe
     */
    public abstract void addRecipe(String recipe);

    /**
     * Send a message to the player, wherever he is on the network.
     *
     * @param message text to send
     */
    public abstract void sendMessage(String message);
    /**
     * Send a message with links or hover texts, wherever the player is on the network.
     *
     * @param message parts of the message
     */
    public abstract void sendMessage(TextComponent... message);

    /**
     * Remember on which server the player is.
     *
     * @param serverName name of the server
     */
    public abstract void setCurrentServer(String serverName);

    /** {@return if the player is displayed with his nickname} */
    public abstract boolean isNickEnabled();

    /** Display the player with his nickname. */
    public abstract void enableNick();

    /** Display the player with his real name. */
    public abstract void disableNick();

    /** {@return the name of the server where the player is} */
    public abstract String getCurrentServer();

    /** Save the data into the database and keep it in Redis. */
    public abstract void save();

    /** {@return if the inventory of the player is loaded on his server} */
    public abstract boolean isSync();

    /**
     * Remember if the inventory of the player is loaded on his server.
     *
     * @param value true once the inventory is loaded
     */
    public abstract void setSync(boolean value);

    /**
     * Remove the player from the network.
     *
     * @param message text shown to the player
     * @param disconnectReason cause of the disconnection
     */
    public abstract void disconnect(String message, DisconnectReason disconnectReason);

    /** {@return the friends: identifier of the relationship and name of the friend} */
    public abstract Map<Integer, String> getRelationships();
    /** {@return the friend requests received: identifier of the relationship and name of the sender} */
    public abstract Map<Integer, String> getWaitingRelationships();

    /**
     * Add a friend or a friend request.
     *
     * @param id identifier of the relationship
     * @param secondary name of the other player
     * @param type 1 for a friend, 0 for a request
     */
    public abstract void addRelationships(int id, String secondary, int type);

    /**
     * Remove a friend.
     *
     * @param id identifier of the relationship
     */
    public abstract void removeRelationship(int id);

    /**
     * Remove a friend request.
     *
     * @param id identifier of the relationship
     */
    public abstract void removeWaitingRelationship(int id);

    /**
     * Change the army corps displayed on the game profile.
     *
     * @param armyPrefix symbol of the corps
     * @param armyName name of the corps
     */
    public abstract void updateArmyInfo(String armyPrefix, String armyName);

    /**
     * Add killed titans to the statistics.
     *
     * @param amount number of titans
     */
    public abstract void incrementTitanKilled(int amount);

    /**
     * Add completed dungeons to the statistics.
     *
     * @param amount number of dungeons
     */
    public abstract void incrementDungeonCompleted(int amount);

    /**
     * Check if the reward of a level was claimed.
     *
     * @param jobs job of the reward
     * @param level level of the reward
     * @return if the player has already received it
     */
    public abstract boolean isRewardClaim(Jobs jobs, int level);

    /**
     * Remember if the reward of a level was claimed.
     *
     * @param jobs job of the reward
     * @param level level of the reward
     * @param isClaim true if the player has received it
     */
    public abstract void setRewardClaim(Jobs jobs, int level, boolean isClaim);

    /**
     * Disconnect the player and keep a trace of the sanction.
     *
     * @param reason reason shown to the player
     * @param author moderator who gives the sanction
     * @return the sanction
     */
    public Sanction.SanctionModel kickPlayer(String reason, SnkPlayerModerator author) {
        return createSanction(SanctionType.KICK, reason, Sanction.NO_DURATION, author);
    }

    /** {@return the nickname of the player, or null if his rank does not allow it} */
    public abstract SnkNameablePlayer getNameablePlayer();
}
