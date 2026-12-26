/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.players;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Game profiles of a player. It is saved as JSON: the names of the fields must not change. */
public class ProfileData {
    /** Name of the hidden profile used by the moderators. */
    public static final String MODERATOR_PROFILE = "@mod";

    private List<Profile> profiles = new ArrayList<>();
    private List<Profile> archivedProfiles = new ArrayList<>();
    /** Summary of a game profile, displayed in the menu. */
    public static class Profile {
        private final UUID uuid;
        private String name;
        private Long lastSeen = 0L;
        private Long playTime = 0L;
        private String army = null;
        private int jobs = -1;
        private int titanKilled = 0;
        private int dungeonCompleted = 0;

        /**
         * Create a profile.
         *
         * @param uuid id of the profile
         * @param name name of the profile
         */
        public Profile(UUID uuid, String name) {
            this.uuid = uuid;
            this.name = name;
            this.lastSeen = System.currentTimeMillis();
        }

        /** {@return the last time the profile was used, in milliseconds} */
        public Long getLastSeen() {
            if (lastSeen == null) {
                this.lastSeen = System.currentTimeMillis();
            }

            return lastSeen;
        }

        /** {@return the level of the soldier job, -1 if the profile was never used} */
        public int getJobs() {
            return jobs;
        }

        /**
         * Change the level of the soldier job.
         *
         * @param jobs new level
         */
        public void setJobs(int jobs) {
            this.jobs = jobs;
        }

        /** {@return the number of killed titans} */
        public int getTitanKilled() {
            return titanKilled;
        }

        /**
         * Change the number of killed titans.
         *
         * @param titanKilled new number
         */
        public void setTitanKilled(int titanKilled) {
            this.titanKilled = titanKilled;
        }

        /** {@return the number of completed dungeons} */
        public int getDungeonCompleted() {
            return dungeonCompleted;
        }

        /**
         * Change the number of completed dungeons.
         *
         * @param dungeonCompleted new number
         */
        public void setDungeonCompleted(int dungeonCompleted) {
            this.dungeonCompleted = dungeonCompleted;
        }

        /**
         * Change the army corps.
         *
         * @param army symbol and name of the corps
         */
        public void setArmy(String army) {
            this.army = army;
        }

        /**
         * Change the level of the soldier job.
         *
         * @param jobs new level
         */
        public void setJob(int jobs) {
            this.jobs = jobs;
        }

        /** {@return the symbol and the name of the army corps, or null} */
        public String getArmy() {
            return army;
        }

        /** {@return the level of the soldier job, -1 if the profile was never used} */
        public int getJob() {
            return jobs;
        }

        /** {@return the play time, in seconds} */
        public Long getPlayTime() {
            return playTime;
        }

        /**
         * Change the play time.
         *
         * @param playTime new time, in seconds
         */
        public void setPlayTime(Long playTime) {
            this.playTime = playTime;
        }

        /**
         * Change the last time the profile was used.
         *
         * @param lastSeen timestamp in milliseconds
         */
        public void setLastSeen(Long lastSeen) {
            this.lastSeen = lastSeen;
        }

        /**
         * Rename the profile.
         *
         * @param name new name
         */
        public void setName(String name) {
            this.name = name;
        }

        /** {@return the id of the profile} */
        public UUID getUuid() {
            return uuid;
        }

        /** {@return the name of the profile} */
        public String getName() {
            return name;
        }
    }

    /** {@return the profiles that the player can use} */
    public List<Profile> getProfiles() {
        return profiles;
    }

    /**
     * Add a profile.
     *
     * @param profile profile to add
     * @return this object
     */
    public ProfileData add(Profile profile) {
        profiles.add(profile);

        return this;
    }

    /**
     * Replace the profiles.
     *
     * @param profiles new profiles
     */
    public void setProfiles(List<Profile> profiles) {
        this.profiles = profiles;
    }

    /** {@return the deleted profiles, which can be recovered} */
    public List<Profile> getArchivedProfiles() {
        return archivedProfiles;
    }

    /**
     * Replace the deleted profiles.
     *
     * @param archivedProfiles new profiles
     */
    public void setArchivedProfiles(List<Profile> archivedProfiles) {
        this.archivedProfiles = archivedProfiles;
    }
}
