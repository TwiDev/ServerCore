/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.squad;

import java.util.HashMap;
import java.util.UUID;

/** Members and upgrades of a squad. It is saved as JSON: the names of the fields must not change. */
public class SquadData {
    private HashMap<UUID, SquadRank> members = new HashMap<>();

    /** Value of each upgrade. */
    public HashMap<SquadUpgrades, Integer> upgrades = new HashMap<>();

    /** Create a squad without members and without upgrades. */
    public SquadData() {
        for (SquadUpgrades value : SquadUpgrades.values()) {
            upgrades.put(value, value.getDefaultValue());
        }
    }

    /** {@return the rank of each member, by unique id} */
    public HashMap<UUID, SquadRank> getMembers() {
        return members;
    }

    /**
     * Replace the members.
     *
     * @param members rank of each member, by unique id
     * @return this object
     */
    public SquadData setMembers(HashMap<UUID, SquadRank> members) {
        this.members = members;

        return this;
    }

    /**
     * Read the rank of a member.
     *
     * @param uuid unique id of the player
     * @return the rank, or null if the player is not a member
     */
    public SquadRank getRank(UUID uuid) {
        return members.get(uuid);
    }

    /**
     * Add a member or change his rank.
     *
     * @param uuid unique id of the player
     * @param squadRank new rank
     * @return this object
     */
    public SquadData setRank(UUID uuid, SquadRank squadRank) {
        members.put(uuid, squadRank);

        return this;
    }

    /**
     * Check if a player leads the squad.
     *
     * @param uuid unique id of the player
     * @return if his rank is {@link SquadRank#CHEF}
     */
    public boolean isOwner(UUID uuid) {
        return members.get(uuid) == SquadRank.CHEF;
    }

    /**
     * Check if a player is a member.
     *
     * @param uuid unique id of the player
     * @return if the player is in the squad
     */
    public boolean hasPlayer(UUID uuid) {
        return members.containsKey(uuid);
    }

    /**
     * Remove a member.
     *
     * @param uuid unique id of the player
     * @return this object
     */
    public SquadData delMember(UUID uuid) {
        members.remove(uuid);

        return this;
    }

    /**
     * Change an upgrade.
     *
     * @param squadUpgrades upgrade to change
     * @param i new value
     * @return this object
     */
    public SquadData setUpgrade(SquadUpgrades squadUpgrades, int i) {
        upgrades.put(squadUpgrades, i);

        return this;
    }

    /**
     * Read an upgrade.
     *
     * @param squadUpgrades upgrade to read
     * @return the value
     */
    public int getUpgrade(SquadUpgrades squadUpgrades) {
        return upgrades.get(squadUpgrades);
    }
}
