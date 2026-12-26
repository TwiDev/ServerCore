/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.squad;

import com.google.gson.Gson;

import java.util.HashMap;

/** What each rank of a squad can do. It is saved as JSON: the name of the field must not change. */
public class SquadPermissions {
    /** Allowed ranks of each permission, as JSON. */
    public HashMap<String, String> clansPerms = new HashMap<>();

    /**
     * Use existing permissions.
     *
     * @param clansPerms allowed ranks of each permission, as JSON
     */
    public SquadPermissions(HashMap<String, String> clansPerms) {
        this.clansPerms = clansPerms;
    }

    /** Use the default permissions. */
    public SquadPermissions() {
        for (SquadPerms c : SquadPerms.values()) {
            clansPerms.put(c.toString(), new Gson().toJson(new SquadPerms.PermsParameter().loadByDefault(c)));
        }
    }

    /**
     * Change the ranks which have a permission.
     *
     * @param key permission to change
     * @param value allowed ranks
     */
    public void registerPermission(SquadPerms key, SquadPerms.PermsParameter value) {
        clansPerms.put(key.toString(), new Gson().toJson(value));
    }

    /** {@return the allowed ranks of each permission, as JSON} */
    public HashMap<SquadPerms, String> getClansPerms() {
        HashMap<SquadPerms, String> perms = new HashMap<>();

        for (SquadPerms value : SquadPerms.values()) {
            perms.put(value, clansPerms.get(value.toString()));
        }

        return perms;
    }

    /**
     * Read the ranks which have a permission.
     *
     * @param key permission to read
     * @return the allowed ranks
     */
    public SquadPerms.PermsParameter getParamPerms(SquadPerms key) {
        return new Gson().fromJson(clansPerms.get(key.toString()), SquadPerms.PermsParameter.class);
    }

    /**
     * Check if a rank has a permission.
     *
     * @param key permission to check
     * @param clansRank rank of the member
     * @return if the action is allowed
     */
    public boolean hasPermissions(SquadPerms key, SquadRank clansRank) {
        if (clansRank == SquadRank.CHEF) {
            return true;
        }

        if (clansRank == SquadRank.UNDEFINED || clansRank == SquadRank.WAITING) {
            return false;
        }

        return new Gson().fromJson(clansPerms.get(key.toString()), SquadPerms.PermsParameter.class).getValues().get(clansRank);
    }
}
