/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.squad;

/** Summary of a squad, displayed in the lists. It does not load the squad into Redis. */
public class SquadInfo {
    private final int id, level;
    private final String name, data, solde, parameters, description;

    /**
     * Create a summary.
     *
     * @param id identifier
     * @param level level
     * @param name name
     * @param data members and upgrades, as JSON
     * @param solde money of the bank
     * @param parameters parameters, as JSON
     * @param description description
     */
    public SquadInfo(int id, int level, String name, String data, String solde, String parameters, String description) {
        this.id = id;
        this.level = level;
        this.name = name;
        this.data = data;
        this.solde = solde;
        this.parameters = parameters;
        this.description = description;
    }

    /** {@return the description} */
    public String getDescription() {
        return description;
    }

    /** {@return the identifier} */
    public int getId() {
        return id;
    }

    /** {@return the level} */
    public int getLevel() {
        return level;
    }

    /** {@return the name} */
    public String getName() {
        return name;
    }

    /** {@return the members and the upgrades, as JSON} */
    public String getData() {
        return data;
    }

    /** {@return the money of the bank} */
    public String getSolde() {
        return solde;
    }

    /** {@return the parameters, as JSON} */
    public String getParameters() {
        return parameters;
    }
}
