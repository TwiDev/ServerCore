/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.squad;

import java.util.NoSuchElementException;
import eu.snk.common.redis.keys.SquadRedis;
import eu.snk.common.database.model.SquadTemplate;
import eu.snk.common.database.Database;
import com.google.gson.Gson;
import eu.snk.api.SnkAPI;
import eu.snk.api.manager.redisson.template.RedissonTemplate;
import eu.snk.api.squad.Squad;
import eu.snk.api.squad.SquadData;
import eu.snk.api.squad.SquadHouse;
import eu.snk.api.squad.SquadPermissions;
import eu.snk.api.squad.SquadRank;
import eu.snk.api.squad.SquadRequest;
import eu.snk.api.squad.parameters.SquadParameters;
import eu.snk.common.redis.Redis;
import eu.snk.common.utils.JsonList;
import eu.snk.api.utils.JsonMap;
import org.redisson.api.RBucket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Squad in use, whose data is in Redis.
 *
 * <p>A marker in Redis expires a few seconds after the last use. The proxy then saves the squad and removes it.
 */
public class SnkSquad implements Squad {
    private RedissonTemplate<SquadRedis> redis;

    private long id;

    /**
     * Load a squad by id, from Redis if possible, from the database otherwise.
     *
     * @param id identifier of the squad
     * @throws NoSuchElementException if the squad does not exist
     */
    public SnkSquad(long id) {
        this.id = id;

        if (SnkAPI.get().getSquadManager().exists(id)) {
            this.redis = Redis.template(SquadRedis.class, id).setupCache(SquadTemplate.class);
        } else {
            this.loadModel(Database.squads().find(id).orElseThrow(() -> new NoSuchElementException("Unknown squad " + id)));
        }

        // Marker used by the proxy to know if the squad is still used
        RBucket<Integer> bucket = Redis.client().getBucket("squadCache:" + redis.getString(SquadRedis.SQUAD_NAME));

        bucket.set(0);
        bucket.clearExpire();
        bucket.expire(45, TimeUnit.SECONDS);
    }

    /**
     * Create a new squad.
     *
     * @param name name of the squad
     * @param author unique id of the player who creates it, and becomes its leader
     */
    public SnkSquad(String name, UUID author) {
        this.loadModel(Database.squads().findOrCreate(name));

        setData(this.getData().setRank(author, SquadRank.CHEF));
    }

    /**
     * Load an existing squad by name from the database.
     *
     * @param name name of the squad
     * @throws NoSuchElementException if the squad does not exist
     */
    public SnkSquad(String name) {
        this.loadModel(Database.squads().findByName(name).orElseThrow(() -> new NoSuchElementException("Unknown squad " + name)));
    }

    /**
     * Copy the squad into redis and register it as loaded.
     */
    private void loadModel(SquadTemplate model) {
        this.id = ((Number) model.getPrimaryValue()).longValue();
        this.redis = Redis.template(SquadRedis.class, id).setupModel(model);

        if (redis.getString(SquadRedis.SQUAD_PERMS).equals("empty")) {
            this.savePermissions(new SquadPermissions());
        }

        Redis.client().getMap(SnkSquadManager.REDIS_KEY).put(redis.getString(SquadRedis.SQUAD_NAME), String.valueOf(id));
    }

    @SuppressWarnings("unchecked")
    private <T> HashMap<String, T> readMap(SquadRedis key) {
        return new Gson().fromJson(redis.getString(key), JsonMap.class).getHashMap();
    }

    private void writeMap(SquadRedis key, HashMap<?, ?> map) {
        redis.setString(key, new Gson().toJson(new JsonMap<>(map)));
    }

    private SnkSquadRequests getRequests() {
        return SnkSquadRequests.fromJson(redis.getString(SquadRedis.SQUAD_REQUESTS));
    }

    @Override
    public long getId() {
        return id;
    }

    @Override
    public long getSolde() {
        return redis.getLong(SquadRedis.SQUAD_SOLDE);
    }

    @Override
    public void setSolde(long l) {
        redis.setLong(SquadRedis.SQUAD_SOLDE, l);
    }

    @Override
    public SquadData getData() {
        return new Gson().fromJson(redis.getString(SquadRedis.SQUAD_DATA), SquadData.class);
    }

    @Override
    public void setData(SquadData squadData) {
        redis.setString(SquadRedis.SQUAD_DATA, new Gson().toJson(squadData));
    }

    @Override
    public SquadHouse getHouse() {
        return new Gson().fromJson(redis.getString(SquadRedis.SQUAD_HOUSE), SquadHouse.class);
    }

    @Override
    public SquadPermissions getPermissions() {
        return new Gson().fromJson(redis.getString(SquadRedis.SQUAD_PERMS), SquadPermissions.class);
    }

    @Override
    public void savePermissions(SquadPermissions squadPermissions) {
        redis.setString(SquadRedis.SQUAD_PERMS, new Gson().toJson(squadPermissions));
    }

    @Override
    public void setHouse(SquadHouse squadHouse) {
        redis.setString(SquadRedis.SQUAD_HOUSE, new Gson().toJson(squadHouse));
    }

    @Override
    public String getName() {
        return redis.getString(SquadRedis.SQUAD_NAME);
    }

    @Override
    public void setName(String s) {
        redis.setString(SquadRedis.SQUAD_NAME, s);
    }

    @Override
    public String getDescription() {
        return redis.getString(SquadRedis.SQUAD_DESCRIPTION);
    }

    @Override
    public void setDescription(String s) {
        redis.setString(SquadRedis.SQUAD_DESCRIPTION, s);
    }

    @Override
    public long getAuthor() {
        return 0;
    }

    @Override
    public HashMap<SquadParameters, Object> getParameters() {
        HashMap<SquadParameters, Object> parameters = new HashMap<>();
        // The keys are stored as text in the json
        this.<Object>readMap(SquadRedis.SQUAD_PARAMETERS).forEach((key, value) -> parameters.put(SquadParameters.valueOf(key), value));

        return parameters;
    }

    @Override
    public Object getParameter(SquadParameters squadParameters) {
        return readMap(SquadRedis.SQUAD_PARAMETERS).get(squadParameters.toString());
    }

    @Override
    public void updateParameter(SquadParameters squadParameters, Object value) {
        HashMap<String, String> parameters = readMap(SquadRedis.SQUAD_PARAMETERS);
        parameters.put(squadParameters.toString(), value.toString());

        writeMap(SquadRedis.SQUAD_PARAMETERS, parameters);
    }

    @Override
    public void setParameters(HashMap<SquadParameters, Object> parameters) {
        writeMap(SquadRedis.SQUAD_PARAMETERS, parameters);
    }

    @Override
    public long getLevel() {
        return redis.getLong(SquadRedis.SQUAD_LEVEL);
    }

    @Override
    public void setLevel(long i) {
        redis.setLong(SquadRedis.SQUAD_LEVEL, i);
    }

    @Override
    public long getXP() {
        return redis.getLong(SquadRedis.SQUAD_XP);
    }

    @Override
    public void setXP(long l) {
        redis.setLong(SquadRedis.SQUAD_XP, l);
    }

    @Override
    public void addXP(long l) {
        setXP(getXP() + l);
    }

    @Override
    public HashMap<String, Object> getCurrentAchievements() {
        return readMap(SquadRedis.SQUAD_CURRENT_ACHIEVEMENTS);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> getCompletedAchievement() {
        return new Gson().fromJson(redis.getString(SquadRedis.SQUAD_COMPLETED_ACHIEVEMENTS), JsonList.class).getList();
    }

    @Override
    public void setCurrentAchievements(HashMap<String, Object> achievements) {
        writeMap(SquadRedis.SQUAD_CURRENT_ACHIEVEMENTS, achievements);
    }

    @Override
    public void setCompletedAchievement(List<String> list) {
        redis.setString(SquadRedis.SQUAD_COMPLETED_ACHIEVEMENTS, new Gson().toJson(new JsonList<>(list)));
    }

    @Override
    public void updateCurrentAchievement(String achievement, Object progress) {
        HashMap<String, Object> achievements = getCurrentAchievements();
        achievements.put(achievement, progress);

        setCurrentAchievements(achievements);
    }

    @Override
    public void removeCurrentAchievement(String achievement) {
        HashMap<String, Object> achievements = getCurrentAchievements();
        achievements.remove(achievement);

        setCurrentAchievements(achievements);
    }

    @Override
    public void completeAchievement(String achievement) {
        List<String> achievements = getCompletedAchievement();
        achievements.add(achievement);

        setCompletedAchievement(achievements);
    }

    @Override
    public List<SquadRequest> getPendingRequestState() {
        return new ArrayList<>(getRequests().getRequests().values());
    }

    @Override
    public void addPendingRequestState(SquadRequest squadRequest) {
        SnkSquadRequests requests = getRequests();
        requests.getRequests().put(squadRequest.getRequestUUID(), squadRequest);

        redis.setString(SquadRedis.SQUAD_REQUESTS, requests.toJson());
    }

    @Override
    public void removePendingRequestState(UUID uuid) {
        SnkSquadRequests requests = getRequests();
        requests.getRequests().remove(uuid);

        redis.setString(SquadRedis.SQUAD_REQUESTS, requests.toJson());
    }

    @Override
    public void clearCache() {
        Redis.client().getMap(SnkSquadManager.REDIS_KEY).remove(getName());

        redis.clearCache();
    }
}
