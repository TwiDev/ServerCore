/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.players;

import eu.snk.common.redis.keys.ProfileRedis;
import eu.snk.common.redis.keys.PlayerRedis;
import eu.snk.common.database.model.JobTemplate;
import eu.snk.common.database.model.WalletTemplate;
import eu.snk.common.database.model.PlayerDataTemplate;
import eu.snk.common.database.model.PlayerTemplate;
import eu.snk.common.database.model.RelationshipTemplate;
import eu.snk.common.database.Database;
import ch.twidev.swiftlogin.api.SwiftLogin;
import ch.twidev.swiftlogin.api.players.SwiftPlayer;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import eu.snk.api.SnkAPI;
import eu.snk.api.manager.redisson.template.RedissonTemplate;
import eu.snk.api.moderators.Sanction;
import eu.snk.api.moderators.SanctionType;
import eu.snk.api.moderators.SnkPlayerModerator;
import eu.snk.api.players.SnkNameablePlayer;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.players.SnkPlayerSettings;
import eu.snk.api.players.data.DisconnectedPlayers;
import eu.snk.api.players.data.Jobs;
import eu.snk.api.players.data.jobs.JobData;
import eu.snk.api.players.data.quests.QuestsDataKey;
import eu.snk.api.players.util.DisconnectReason;
import eu.snk.api.rank.RankList;
import eu.snk.api.squad.SquadRequest;
import eu.snk.common.players.data.CJobData;
import eu.snk.common.redis.Redis;
import eu.snk.common.redis.RedisTopics;
import eu.snk.common.squad.SnkSquadRequests;
import eu.snk.api.utils.JsonMap;
import eu.snk.common.utils.NetworkMessage;
import eu.snk.common.utils.Ranks;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import org.redisson.api.RBucket;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Connected player, whose data is in Redis.
 *
 * <p><b>Life cycle</b>
 *
 * <p>The proxy creates the object with {@link #NetworkPlayer(SwiftLogin, String)} when the player joins: his account is copied from the
 * database to Redis. The player then chooses a game profile, loaded with {@link #loadProfile(int)}. When he leaves, {@link
 * #clearPlayer()} saves everything and empties Redis.
 *
 * <p>The other servers create the object with {@link #NetworkPlayer(UUID)}. It is light: each method reads or writes one value in
 * Redis.
 */
public class NetworkPlayer extends SnkPlayer {
    private static final Logger LOGGER = Logger.getLogger(NetworkPlayer.class.getSimpleName());

    private static final int MAX_ARCHIVED_PROFILES = 32;

    private RedissonTemplate<PlayerRedis> playerRedis;

    private RedissonTemplate<ProfileRedis> profileRedis;

    private UUID uuid;

    private List<Sanction.SanctionModel> sanctionList = new ArrayList<>();

    /**
     * Use a player who is already loaded.
     *
     * @param uuid unique id of the player
     */
    public NetworkPlayer(UUID uuid) {
        this.uuid = uuid;

        this.initPlayer(uuid);
    }

    /**
     * Load a player from the database.
     *
     * @param s name of the player
     * @param uuid unique id of the player
     */
    public NetworkPlayer(String s, UUID uuid) {
        this.uuid = uuid;

        this.initPlayer(uuid, s);
    }

    /**
     * Load a player from the database when he joins the network.
     *
     * @param swiftLogin plugin which checked the identity of the player
     * @param name name of the player
     */
    public NetworkPlayer(SwiftLogin<?> swiftLogin, String name) {
        this.initPlayer(swiftLogin, name);
    }

    @Override
    public void initPlayer(UUID uuid) {
        this.uuid = uuid;
        this.playerRedis = Redis.template(PlayerRedis.class, uuid.toString()).setupCache(PlayerTemplate.class, WalletTemplate.class);

        if (hasProfileLoaded()) {
            this.profileRedis =
                    Redis.template(ProfileRedis.class, getProfileUUID().toString()).setupCache(PlayerDataTemplate.class, JobTemplate.class);
        }
    }

    /**
     * Redis bucket which contains the uuid of the profile currently used by the player.
     */
    private RBucket<String> activeProfile(RedissonClient client) {
        return client.getBucket("players/" + uuid + "/" + PlayerRedis.ACTIVE_PROFILE.toString().toLowerCase());
    }

    /**
     * Redis bucket of a player key, without checking if it already exists.
     */
    private RBucket<String> bucket(RedissonClient client, PlayerRedis key) {
        return client.getBucket(playerRedis.getPath() + key.toString().toLowerCase());
    }

    @Override
    @Deprecated
    public void initPlayer(String s) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void initPlayer(SwiftLogin<?> swiftLogin, String s) {
        if (swiftLogin == null) return;

        SwiftPlayer user = swiftLogin.getProfileManager().getProfileByName(s).orElse(null);
        if (user == null) return;

        this.initPlayer(user.isPremium() ? user.getPremiumId() : user.getUniqueId(), s);
    }

    /**
     * Copy the account of a player from the database to Redis, and remove his rank if it has expired.
     *
     * @param uuid unique id of the player
     * @param name current name of the player
     */
    public void initPlayer(UUID uuid, String name) {
        this.uuid = uuid;

        this.playerRedis = Redis.template(PlayerRedis.class, uuid.toString())
                                   .setupModel(Database.players().findOrCreate(uuid, name), Database.players().findWallet(uuid));

        this.initRelationships(name);

        if (!name.equals(playerRedis.getString(PlayerRedis.MEMBER_NAME))) {
            playerRedis.setString(PlayerRedis.MEMBER_NAME, name);
        }

        // Rank expiration
        if (this.getRankExpiration() != 0 && this.getRankExpiration() < System.currentTimeMillis()) {
            this.setPower(RankList.PLAYER.getPower());
            this.setRankExpiration(0);
        }

        // Add the settings created since the last connection
        RMap<String, Object> playerSettings = playerRedis.getHashMap(PlayerRedis.MEMBER_SETTINGS);
        for (SnkPlayerSettings settings : SnkPlayerSettings.values()) {
            if (!playerSettings.containsKey(settings.toString())) {
                this.setSetting(settings, settings.getDefaultValue());
            }
        }

        Redis.client().getMap(PlayerManager.PLAYERS_MAP).put(name, uuid.toString());
    }

    /**
     * Load the friends and the friend requests of the player into redis.
     */
    private void initRelationships(String name) {
        for (RelationshipTemplate relationship : Database.relationships().findByMember(uuid)) {
            String primaryName = relationship.getPrimaryMemberName().getValue();
            String secondaryName = relationship.getSecondaryMemberName().getValue();

            if (relationship.isAccepted()) {
                String friendName = primaryName.equals(name) ? secondaryName : primaryName;
                this.addRelationships(relationship.getId(), friendName, RelationshipTemplate.FRIENDS);
            } else if (secondaryName.equals(name)) {
                this.addRelationships(relationship.getId(), primaryName, RelationshipTemplate.PENDING);
            }
        }
    }

    @Override
    public String getName() {
        return playerRedis.getString(PlayerRedis.MEMBER_NAME);
    }

    @Override
    public boolean isConnected() {
        return true;
    }

    @Override
    public void loadSanction() {
        this.sanctionList = Database.sanctions().findByTarget(getUUID());
    }

    @Override
    public long getSolde() {
        return playerRedis.getLong(PlayerRedis.MEMBER_SOLDE);
    }

    @Override
    public long getCoins() {
        return 0;
    }

    @Override
    public String getScad() {
        return playerRedis.getString(PlayerRedis.MEMBER_SCAD);
    }

    @Override
    public void setSolde(long l) {
        playerRedis.setLong(PlayerRedis.MEMBER_SOLDE, l);
    }

    @Override
    public void setCoins(long l) {
        playerRedis.setLong(PlayerRedis.MEMBER_COINS, l);
    }

    @Override
    public void setScad(String s) {
        playerRedis.setString(PlayerRedis.MEMBER_SCAD, s);
    }

    @Override
    public long getPower() {
        return playerRedis.getLong(PlayerRedis.MEMBER_POWER);
    }

    @Override
    public void setPower(long l) {
        playerRedis.setLong(PlayerRedis.MEMBER_POWER, l);
    }

    @Override
    public List<String> getAreas() {
        return new Gson().fromJson(profileRedis.getString(ProfileRedis.MEMBER_AREAS), new TypeToken<List<String>>() {}.getType());
    }

    @Override
    public void setAreas(List<String> list) {
        profileRedis.setString(ProfileRedis.MEMBER_AREAS, new Gson().toJson(list));
    }

    @Override
    public void findArea(String s) {
        List<String> l = getAreas();

        l.add(s);

        this.setAreas(l);
    }

    @Override
    public int getLevel(Jobs jobs) {
        // Gson reads every number as a double
        String level = getJobMap(ProfileRedis.JOB_LEVELS).getHashMap().get(jobs.toString()).toString();

        return Math.toIntExact(Math.round(Double.parseDouble(level)));
    }

    @SuppressWarnings("unchecked")
    private JsonMap<String, Object> getJobMap(ProfileRedis key) {
        return new Gson().fromJson(profileRedis.getString(key), JsonMap.class);
    }

    /**
     * Key of the experience of a job, for example {@code JOB_MINER}.
     */
    private static ProfileRedis experienceKey(Jobs jobs) {
        return ProfileRedis.valueOf("JOB_" + jobs);
    }

    @Override
    public int getProgression(Jobs jobs) {
        return Math.toIntExact(profileRedis.getLong(experienceKey(jobs)));
    }

    @Override
    public void setLevel(Jobs jobs, Integer level) {
        JsonMap<String, Object> levels = getJobMap(ProfileRedis.JOB_LEVELS);
        levels.getHashMap().put(jobs.toString(), level);

        profileRedis.setString(ProfileRedis.JOB_LEVELS, new Gson().toJson(levels));
    }

    @Override
    public void setProgression(Jobs jobs, Integer progression) {
        profileRedis.setLong(experienceKey(jobs), progression.longValue());
    }

    @Override
    public void addLevel(Jobs jobs) {
        this.setLevel(jobs, getLevel(jobs) + 1);
    }

    @Override
    public void addProgression(Jobs jobs, Integer integer) {
        this.setProgression(jobs, getProgression(jobs) + integer);
    }

    @Override
    public List<String> getRecipes() {
        return new Gson().fromJson(profileRedis.getString(ProfileRedis.MEMBER_RECIPES), new TypeToken<List<String>>() {}.getType());
    }

    @Override
    public void setRecipes(List<String> list) {
        profileRedis.setString(ProfileRedis.MEMBER_RECIPES, new Gson().toJson(list));
    }

    @Override
    public void addRecipe(String s) {
        List<String> recipes = getRecipes();
        recipes.add(s);
        this.setRecipes(recipes);
    }

    @Override
    public void sendMessage(String s) {
        Redis.publishJson(RedisTopics.NETWORK_MESSAGES, new NetworkMessage(this.getName(), s, false));
    }

    @Override
    public void sendMessage(TextComponent... textComponents) {
        if (textComponents.length == 1) {
            this.sendMessage(textComponents[0].toLegacyText());
            return;
        }

        Redis.publishJson(
                RedisTopics.NETWORK_MESSAGES, new NetworkMessage(this.getName(), ComponentSerializer.toString(textComponents), true));
    }

    @Override
    public void setCurrentServer(String s) {
        bucket(playerRedis.getConnection(), PlayerRedis.SERVER).set(s);
    }

    @Override
    public boolean isNickEnabled() {
        return playerRedis.getLong(PlayerRedis.MEMBER_NICKNAME_ACTIVATE) == 1L;
    }

    @Override
    public void enableNick() {
        playerRedis.setLong(PlayerRedis.MEMBER_NICKNAME_ACTIVATE, 1L);
    }

    @Override
    public void disableNick() {
        playerRedis.setLong(PlayerRedis.MEMBER_NICKNAME_ACTIVATE, 0L);
    }

    @Override
    public String getCurrentServer() {
        return playerRedis.getString(PlayerRedis.SERVER);
    }

    @Override
    public void save() {
        this.playerRedis.saveData(SnkAPI.get().getSQLDriver());

        if (profileRedis != null) {
            this.profileRedis.saveData(SnkAPI.get().getSQLDriver());
        }
    }

    @Override
    public boolean isSync() {
        if (profileRedis == null) return false;

        // The key does not exist while the inventory is not loaded: parseBoolean(null) is false
        return Boolean.parseBoolean(syncBucket(profileRedis.getAvailableConnection()).get());
    }

    private RBucket<String> syncBucket(RedissonClient client) {
        return client.getBucket(profileRedis.getPath() + ProfileRedis.MEMBER_SYNC.toString().toLowerCase());
    }

    @Override
    public void setSync(boolean b) {
        if (profileRedis == null) return;

        syncBucket(profileRedis.getConnection()).set(Boolean.toString(b));
    }

    @Override
    public void disconnect(String s, DisconnectReason disconnectReason) {}

    @Override
    public Map<Integer, String> getRelationships() {
        return playerRedis.getHashMap(PlayerRedis.RELATIONSHIPS);
    }

    @Override
    public Map<Integer, String> getWaitingRelationships() {
        return playerRedis.getHashMap(PlayerRedis.WAITING_RELATIONSHIPS);
    }

    @Override
    public void addRelationships(int s, String secondary, int i) {
        playerRedis.getWritableHashMap(i == RelationshipTemplate.FRIENDS ? PlayerRedis.RELATIONSHIPS : PlayerRedis.WAITING_RELATIONSHIPS)
                .put(s, secondary);
    }

    @Override
    public void removeRelationship(int s) {
        playerRedis.getWritableHashMap(PlayerRedis.RELATIONSHIPS).remove(s);
    }

    @Override
    public void removeWaitingRelationship(int i) {
        playerRedis.getWritableHashMap(PlayerRedis.WAITING_RELATIONSHIPS).remove(i);
    }

    @Override
    public void updateArmyInfo(String armyPrefix, String armyName) {
        if (!hasProfileLoaded()) return;

        ProfileData profileData = this.getProfiles();
        findActiveProfile(profileData).ifPresent(profile -> profile.setArmy(armyPrefix + " " + armyName));

        this.saveProfiles(profileData);
    }

    @Override
    public void incrementTitanKilled(int i) {}

    @Override
    public void incrementDungeonCompleted(int i) {}

    @Override
    public boolean isRewardClaim(Jobs jobs, int level) {
        // Claimed rewards are stored as a bit set: one bit for each level
        return getClaimedRewards(getJobMap(ProfileRedis.JOB_DATA), jobs).testBit(level);
    }

    private BigInteger getClaimedRewards(JsonMap<String, Object> jobData, Jobs jobs) {
        return new BigInteger(jobData.getHashMap().get(jobs.toString()).toString());
    }

    @Override
    public void setRewardClaim(Jobs jobs, int level, boolean isClaim) {
        JsonMap<String, Object> jobData = getJobMap(ProfileRedis.JOB_DATA);

        BigInteger claimed = getClaimedRewards(jobData, jobs);
        claimed = isClaim ? claimed.setBit(level) : claimed.clearBit(level);
        jobData.getHashMap().put(jobs.toString(), claimed.toString());

        profileRedis.setString(ProfileRedis.JOB_DATA, new Gson().toJson(jobData));
    }

    @Override
    public SnkNameablePlayer getNameablePlayer() {
        if (this.getPower() < RankList.GUIDE.getPower()) return null;

        return new NameablePlayer(this);
    }

    @Override
    public RankList getRank() {
        RankList rank = Ranks.fromPower(getPower());

        return rank != null ? rank : RankList.PLAYER;
    }

    @Override
    public long getRankExpiration() {
        return playerRedis.getLong(PlayerRedis.MEMBER_POWER_RESET);
    }

    @Override
    public void setRankExpiration(long l) {
        playerRedis.setLong(PlayerRedis.MEMBER_POWER_RESET, l);
    }

    @Override
    public List<SquadRequest> getClosedSquadRequest() {
        return new ArrayList<>(SnkSquadRequests.fromJson(playerRedis.getString(PlayerRedis.MEMBER_SCAD_CLOSED)).getRequests().values());
    }

    @Override
    public SquadRequest getCurrentSquadRequest() {
        SnkSquadRequests snkSquadRequests = SnkSquadRequests.fromJson(playerRedis.getString(PlayerRedis.MEMBER_SCAD_CLOSED));
        if (snkSquadRequests.getCurrentSquadRequest() == null) return null;
        return snkSquadRequests.getRequests().get(snkSquadRequests.getCurrentSquadRequest());
    }

    @Override
    public void setSquadRequest(SquadRequest squadRequest) {
        SnkSquadRequests snkSquadRequests = SnkSquadRequests.fromJson(playerRedis.getString(PlayerRedis.MEMBER_SCAD_CLOSED));
        if (squadRequest == null) {
            snkSquadRequests.setCurrentSquadRequest(null);
        } else {
            snkSquadRequests.setCurrentSquadRequest(squadRequest.getRequestUUID());
            snkSquadRequests.getRequests().put(squadRequest.getRequestUUID(), squadRequest);
        }

        playerRedis.setString(PlayerRedis.MEMBER_SCAD_CLOSED, snkSquadRequests.toJson());
    }

    @Override
    public void changeSquadRequestState(UUID uuid, SquadRequest.RequestState requestState) {
        SnkSquadRequests requests = SnkSquadRequests.fromJson(playerRedis.getString(PlayerRedis.MEMBER_SCAD_CLOSED));
        if (!requests.getRequests().containsKey(uuid)) return;
        requests.getRequests().get(uuid).setRequestState(requestState);
        playerRedis.setString(PlayerRedis.MEMBER_SCAD_CLOSED, requests.toJson());
    }

    @Override
    public boolean isExists() {
        return true;
    }

    @Override
    public List<Sanction.SanctionModel> getSanction() {
        return sanctionList;
    }

    @Override
    public Sanction.SanctionModel getLastSanction(SanctionType sanctionType) {
        List<Sanction.SanctionModel> sanctionList = getSanction(sanctionType);
        if (sanctionList.isEmpty()) return null;

        return sanctionList.get(0);
    }

    @Override
    public JobData getJob(Jobs jobs) {
        // TODO: read ProfileRedis.JOB_DATA as a CJobData
        return null;
    }

    @Override
    public Object getSetting(String s) {
        return playerRedis.getHashMap(PlayerRedis.MEMBER_SETTINGS).get(s);
    }

    @Override
    public void setSetting(String s, Object o) {
        playerRedis.getWritableHashMap(PlayerRedis.MEMBER_SETTINGS).put(s, o);
    }

    @Override
    public Object getSetting(SnkPlayerSettings snkPlayerSettings) {
        return getSetting(snkPlayerSettings.toString());
    }

    @Override
    public void setSetting(SnkPlayerSettings snkPlayerSettings, Object o) {
        this.setSetting(snkPlayerSettings.toString(), o);
    }

    @Override
    public Object getQuestData(QuestsDataKey questsDataKey) {
        return getQuestData(questsDataKey.getName());
    }

    @Override
    public void setQuestData(QuestsDataKey questsDataKey, Object o) {
        setQuestData(questsDataKey.getName(), o);
    }

    @Override
    public void delQuestData(QuestsDataKey questsDataKey) {
        delQuestData(questsDataKey.getName());
    }

    @Override
    public boolean isQuestDataExists(QuestsDataKey questsDataKey) {
        return isQuestDataExists(questsDataKey.getName());
    }

    @Override
    public Object getQuestData(String s) {
        return profileRedis.getHashMap(ProfileRedis.MEMBER_QUESTS_DATA).get(s);
    }

    @Override
    public void setQuestData(String s, Object o) {
        profileRedis.getWritableHashMap(ProfileRedis.MEMBER_QUESTS_DATA).put(s, o);
    }

    @Override
    public void delQuestData(String s) {
        profileRedis.getWritableHashMap(ProfileRedis.MEMBER_QUESTS_DATA).remove(s);
    }

    @Override
    public boolean isQuestDataExists(String s) {
        return profileRedis.getHashMap(ProfileRedis.MEMBER_QUESTS_DATA).containsKey(s);
    }

    @Override
    public Map<String, Object> getStoreData() {
        return playerRedis.getHashMap(PlayerRedis.MEMBER_STORE_DATA);
    }

    @Override
    public Map<String, Object> getStoreData(String s) {
        return null;
    }

    @Override
    public boolean isStoreDataExists(String s) {
        return playerRedis.getHashMap(PlayerRedis.MEMBER_STORE_DATA).containsKey(s);
    }

    @Override
    public void setStoreData(String s, Object o) {
        playerRedis.getWritableHashMap(PlayerRedis.MEMBER_STORE_DATA).put(s, o);
    }

    @Override
    public void delStoreData(String s) {
        playerRedis.getWritableHashMap(PlayerRedis.MEMBER_STORE_DATA).remove(s);
    }

    @Override
    public Map<Object, Object> getQuestsData() {
        return profileRedis.getHashMap(ProfileRedis.MEMBER_QUESTS_DATA);
    }

    @Override
    public Map<Object, Object> getQuestsData(String s) {
        return profileRedis.getHashMap(ProfileRedis.MEMBER_QUESTS_DATA)
                .entrySet()
                .stream()
                .filter(e -> e.getKey().toString().contains(s))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public void switchProfile(int i) {
        Redis.publish(RedisTopics.SWITCH_PLAYERS, this.getName());
    }

    /** Save the player into the database and remove him from Redis. */
    public void clearPlayer() {
        RedissonClient client = Redis.client();

        SnkPlayerModerator spm = SnkAPI.get().getModeratorManager().getModerator(uuid);
        if (spm != null) spm.disconnectModerator();

        client.getMap(PlayerManager.PLAYERS_MAP).remove(this.getName());

        if (profileRedis != null && hasProfileLoaded()) {
            this.profileRedis.clearCache();
        }

        if (NameablePlayer.exists(uuid)) {
            SnkNameablePlayer snkNameablePlayer = this.getNameablePlayer();

            if (snkNameablePlayer != null && snkNameablePlayer.exists()) {
                snkNameablePlayer.clear();
            }
        }

        this.playerRedis.clearCache();

        activeProfile(client).delete();
    }

    @Override
    public void disconnectPlayer() {
        UUID profileUUID = hasProfileLoaded() ? this.getProfileUUID() : null;

        Redis.publishJson(RedisTopics.DISCONNECTED_PLAYERS, new DisconnectedPlayers(uuid, profileUUID));
    }

    @Override
    public boolean isLogin() {
        return false;
    }

    @Override
    public UUID getUUID() {
        return uuid;
    }

    @Override
    public UUID getProfileUUID() {
        return UUID.fromString(activeProfile(playerRedis.getAvailableConnection()).get());
    }

    @Override
    public String getProfileName() {
        UUID profileUUID = this.getProfileUUID();

        return this.getProfiles()
                .getProfiles()
                .stream()
                .filter(profile -> profile.getUuid().equals(profileUUID))
                .findAny()
                .map(ProfileData.Profile::getName)
                .orElse(null);
    }

    @Override
    public void clearProfile() {
        if (!hasProfileLoaded()) return;

        int soldierLevel = this.getLevel(Jobs.SOLDIER);
        this.profileRedis.clearCache();

        // Update the play time
        ProfileData profileData = this.getProfiles();
        findActiveProfile(profileData).ifPresent(profile -> {
            long sessionTime = (System.currentTimeMillis() - profile.getLastSeen()) / 1000L;

            profile.setPlayTime(profile.getPlayTime() + sessionTime);
            profile.setJob(soldierLevel);
        });
        this.saveProfiles(profileData);

        activeProfile(playerRedis.getConnection()).deleteAsync();
    }

    @Override
    public void setWaitingSquad(String s) {
        RBucket<String> bucket = bucket(Redis.client(), PlayerRedis.WAITING_SQUAD);
        bucket.set(s);
        bucket.expire(30, TimeUnit.SECONDS);
    }

    @Override
    public String getWaitingSquad() {
        if (!bucket(Redis.reader(), PlayerRedis.WAITING_SQUAD).isExists()) {
            return "none";
        }

        return playerRedis.getString(PlayerRedis.WAITING_SQUAD);
    }

    @Override
    public void loadProfile(int index) {
        ProfileData profileData = getProfiles();

        if (index < 0 || index >= profileData.getProfiles().size()) {
            throw new RuntimeException("Invalid id for profile " + index + " for player " + getName());
        }

        ProfileData.Profile profile = profileData.getProfiles().get(index);
        this.loadProfile(profile.getUuid());

        profile.setLastSeen(System.currentTimeMillis());
        this.saveProfiles(profileData);
    }

    /**
     * Copy a game profile from the database to Redis.
     *
     * @param profileUUID id of the game profile
     */
    public void loadProfile(UUID profileUUID) {
        String id = profileUUID.toString();

        this.profileRedis = Redis.template(ProfileRedis.class, id)
                                    .setupModel(Database.players().findProfileData(profileUUID), Database.players().findJobs(profileUUID));
        activeProfile(playerRedis.getConnection()).set(id);

        LOGGER.info("Profile " + id + " loaded for " + getName());
    }

    @Override
    public boolean hasProfileLoaded() {
        return activeProfile(playerRedis.getAvailableConnection()).isExists();
    }

    /** {@return the game profiles of the player, deleted ones included} */
    public ProfileData getProfiles() {
        return new Gson().fromJson(playerRedis.getString(PlayerRedis.MEMBER_PROFILES), ProfileData.class);
    }

    /**
     * Save the list of the game profiles.
     *
     * @param profileData new list
     */
    public void saveProfiles(ProfileData profileData) {
        playerRedis.setString(PlayerRedis.MEMBER_PROFILES, new Gson().toJson(profileData));
    }

    /**
     * Get the profile currently used by the player.
     */
    private Optional<ProfileData.Profile> findActiveProfile(ProfileData profileData) {
        String activeUuid = activeProfile(playerRedis.getConnection()).get();

        return profileData.getProfiles().stream().filter(profile -> profile.getUuid().toString().equals(activeUuid)).findAny();
    }

    /** {@return the account of the player in Redis} */
    public RedissonTemplate<PlayerRedis> getPlayerRedis() {
        return playerRedis;
    }

    /** {@return the game profile currently used in Redis, or null} */
    public RedissonTemplate<ProfileRedis> getProfileRedis() {
        return profileRedis;
    }

    /**
     * Move a profile to the archived profiles, so it can be recovered later.
     *
     * @param profileUUID unique id of the game profile
     */
    public void deleteProfile(UUID profileUUID) {
        if (hasProfileLoaded()) return;

        ProfileData profileData = getProfiles();
        ProfileData.Profile selectedProfile =
                profileData.getProfiles().stream().filter(profile -> profile.getUuid().equals(profileUUID)).findFirst().orElse(null);
        if (selectedProfile == null) return;

        selectedProfile.setLastSeen(System.currentTimeMillis());
        profileData.getProfiles().remove(selectedProfile);

        List<ProfileData.Profile> archivedProfiles = profileData.getArchivedProfiles();
        if (archivedProfiles.size() >= MAX_ARCHIVED_PROFILES) {
            archivedProfiles.remove(0);
        }
        archivedProfiles.add(selectedProfile);

        this.saveProfiles(profileData);

        LOGGER.info("Player " + getName() + " - " + this.getUUID() + " removed profile " + profileUUID);
    }

    /** Create an empty game profile and add it to the list. */
    public void createProfile() {
        UUID profileUUID = UUID.randomUUID();

        // Create the rows of the profile
        Database.players().findProfileData(profileUUID);
        Database.players().findJobs(profileUUID);

        ProfileData profileData = getProfiles();
        profileData.getProfiles().add(new ProfileData.Profile(profileUUID, "Profil #" + profileData.getProfiles().size()));
        this.saveProfiles(profileData);
    }
}
