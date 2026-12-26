/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.squad;

import eu.snk.api.SnkAPI;
import eu.snk.api.squad.parameters.SquadParameters;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * Group of players with a bank, a house, a level and ranks.
 *
 * <p>The squad is kept in Redis while one of its members uses it, then saved in the database with {@link #clearCache()}.
 */
public interface Squad {
    /**
     * Find a squad.
     *
     * @param name name of the squad
     * @return the squad
     */
    static Squad getSquad(String name) {
        return SnkAPI.get().getSquadManager().getSquad(name);
    }

    /** {@return the identifier} */
    long getId();

    /** {@return the money of the bank} */
    long getSolde();

    /**
     * Change the money of the bank.
     *
     * @param solde new amount
     */
    void setSolde(long solde);

    /** {@return the members and the upgrades} */
    SquadData getData();

    /**
     * Save the members and the upgrades.
     *
     * @param data new members and upgrades
     */
    void setData(SquadData data);

    /** {@return the house of the squad} */
    SquadHouse getHouse();

    /** {@return what each rank can do} */
    SquadPermissions getPermissions();

    /**
     * Save what each rank can do.
     *
     * @param permissions new permissions
     */
    void savePermissions(SquadPermissions permissions);

    /**
     * Change the house of the squad.
     *
     * @param house new house
     */
    void setHouse(SquadHouse house);

    /** {@return the name} */
    String getName();

    /**
     * Change the name.
     *
     * @param name new name
     */
    void setName(String name);

    /** {@return the description, or {@code none}} */
    String getDescription();

    /**
     * Change the description.
     *
     * @param description new description
     */
    void setDescription(String description);

    /** {@return the former numeric id of the creator, always 0} */
    long getAuthor();

    /** {@return the value of each parameter} */
    HashMap<SquadParameters, Object> getParameters();

    /**
     * Read a parameter.
     *
     * @param squadParameters parameter to read
     * @return the value, or null
     */
    Object getParameter(SquadParameters squadParameters);

    /**
     * Change a parameter.
     *
     * @param parameters parameter to change
     * @param value new value
     */
    void updateParameter(SquadParameters parameters, Object value);

    /**
     * Replace every parameter.
     *
     * @param parameters new value of each parameter
     */
    void setParameters(HashMap<SquadParameters, Object> parameters);

    /** {@return the level} */
    long getLevel();

    /**
     * Change the level.
     *
     * @param l new level
     */
    void setLevel(long l);

    /** {@return the experience} */
    long getXP();

    /**
     * Change the experience.
     *
     * @param l new experience
     */
    void setXP(long l);

    /**
     * Add experience.
     *
     * @param l experience to add
     */
    void addXP(long l);

    /** {@return the achievements in progress, with their progress} */
    HashMap<String, Object> getCurrentAchievements();

    /** {@return the names of the completed achievements} */
    List<String> getCompletedAchievement();

    /**
     * Replace the achievements in progress.
     *
     * @param v progress of each achievement
     */
    void setCurrentAchievements(HashMap<String, Object> v);

    /**
     * Replace the completed achievements.
     *
     * @param s names of the achievements
     */
    void setCompletedAchievement(List<String> s);

    /**
     * Change the progress of an achievement.
     *
     * @param s name of the achievement
     * @param o new progress
     */
    void updateCurrentAchievement(String s, Object o);

    /**
     * Stop an achievement in progress.
     *
     * @param s name of the achievement
     */
    void removeCurrentAchievement(String s);

    /**
     * Add an achievement to the completed ones.
     *
     * @param s name of the achievement
     */
    void completeAchievement(String s);

    /** {@return the requests of the players who want to join the squad} */
    List<SquadRequest> getPendingRequestState();

    /**
     * Add a request to join the squad.
     *
     * @param request request to add
     */
    void addPendingRequestState(SquadRequest request);

    /**
     * Remove a request to join the squad.
     *
     * @param uuid identifier of the request
     */
    void removePendingRequestState(UUID uuid);

    /** Save the squad into the database and remove it from Redis. */
    void clearCache();
}
