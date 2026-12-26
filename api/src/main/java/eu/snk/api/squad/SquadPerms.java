/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.squad;

import eu.snk.api.lang.Lang;
import java.util.HashMap;

/** Actions which can be forbidden to some ranks of a squad. The leader can do everything. */
public enum SquadPerms {
    /** Add and remove members. */
    ADD_AND_KICK_MEMBERS(true, false, false, false, Lang.get("squad-permissions.add-and-kick-members.name"),
            Lang.get("squad-permissions.add-and-kick-members.description")),
    /** Change the rank of the members. */
    UPGRADE_MEMBERS(true, false, false, false, Lang.get("squad-permissions.upgrade-members.name"),
            Lang.get("squad-permissions.upgrade-members.description")),
    /** Take money from the bank. */
    WITHDRAW_MONEY(true, true, false, false, Lang.get("squad-permissions.withdraw-money.name"),
            Lang.get("squad-permissions.withdraw-money.description")),
    /** Buy upgrades and change the parameters. */
    UPDATE_CLANS(true, true, false, false, Lang.get("squad-permissions.update-clans.name"),
            Lang.get("squad-permissions.update-clans.description")),
    /** Teleport to the house. */
    TELEPORT_TO_HOME(true, true, true, false, Lang.get("squad-permissions.teleport-to-home.name"),
            Lang.get("squad-permissions.teleport-to-home.description"));

    final boolean major, caporal, member, invite;
    final String displayName, lore;

    SquadPerms(boolean major, boolean caporal, boolean member, boolean invite, String displayName, String lore) {
        this.major = major;
        this.caporal = caporal;
        this.member = member;
        this.invite = invite;
        this.displayName = displayName;
        this.lore = lore;
    }

    /** {@return if the majors are allowed by default} */
    public boolean isMajor() {
        return major;
    }

    /** {@return if the corporals are allowed by default} */
    public boolean isCaporal() {
        return caporal;
    }

    /** {@return if the members are allowed by default} */
    public boolean isMember() {
        return member;
    }

    /** {@return if the guests are allowed by default} */
    public boolean isInvite() {
        return invite;
    }

    /** {@return the name displayed in the menu} */
    public String getDisplayName() {
        return displayName;
    }

    /** {@return the description displayed in the menu} */
    public String getLore() {
        return lore;
    }

    /** Ranks which have a permission. */
    public static class PermsParameter {
        private HashMap<SquadRank, Boolean> values = new HashMap<>();

        /**
         * Use existing values.
         *
         * @param values true for each allowed rank
         */
        public PermsParameter(HashMap<SquadRank, Boolean> values) {
            this.values = values;
        }

        /** Create an empty permission. */
        public PermsParameter() {}

        /** {@return true for each allowed rank} */
        public HashMap<SquadRank, Boolean> getValues() {
            return values;
        }

        /**
         * Replace the allowed ranks.
         *
         * @param values true for each allowed rank
         */
        public void setValues(HashMap<SquadRank, Boolean> values) {
            this.values = values;
        }

        /**
         * Allow or forbid a rank.
         *
         * @param key rank to change
         * @param value true to allow it
         * @return this object
         */
        public PermsParameter setValue(SquadRank key, boolean value) {
            values.put(key, value);

            return this;
        }

        /**
         * Use the default ranks of a permission.
         *
         * @param clansPerms permission to read
         * @return this object
         */
        public PermsParameter loadByDefault(SquadPerms clansPerms) {
            this.values = new HashMap<SquadRank, Boolean>() {
                {
                    put(SquadRank.MAJOR, clansPerms.isMajor());
                    put(SquadRank.CAPORAL, clansPerms.isCaporal());
                    put(SquadRank.MEMBER, clansPerms.isMember());
                    put(SquadRank.INVITE, clansPerms.isInvite());
                }
            };

            return this;
        }
    }
}
