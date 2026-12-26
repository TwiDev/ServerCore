/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database.repository;

import eu.snk.api.drivers.sql.SQLRow;
import eu.snk.api.manager.sql.SQLManager;
import eu.snk.api.manager.sql.templates.SQLPlaceHolder;
import eu.snk.api.manager.sql.templates.models.DefaultsHolders;
import eu.snk.api.squad.SquadComparator;
import eu.snk.api.squad.SquadInfo;
import eu.snk.common.database.Database;
import eu.snk.common.database.model.SquadTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Requests about the squads.
 */
public class SquadRepository {
    /**
     * {@return the squad, if it exists}
     *
     * @param id identifier of the squad
     */
    public Optional<SquadTemplate> find(long id) {
        return squads().find(id);
    }

    /**
     * {@return the squad, if it exists}
     *
     * @param name name of the squad
     */
    public Optional<SquadTemplate> findByName(String name) {
        return squads().findFirst("WHERE squad_name = ?", name);
    }

    /**
     * {@return if a squad already uses this name}
     *
     * @param name name to check
     */
    public boolean exists(String name) {
        return !Database.connection().query("SELECT squad_id FROM members_squad WHERE squad_name = ? LIMIT 1", name).isEmpty();
    }

    /**
     * Find a squad by name, or create it.
     *
     * @param name name of the squad
     * @return the existing or created squad
     */
    public SquadTemplate findOrCreate(String name) {
        return Database.table(SquadTemplate.class, new SQLPlaceHolder(DefaultsHolders.SQUAD_NAME, name)).findOrCreate();
    }

    /**
     * Read one page of the list of the squads, on another thread.
     *
     * @param offset number of squads to skip
     * @param count maximum number of squads
     * @param comparator order of the list. The orders which are not in the database give an empty list
     * @return the future page
     */
    public CompletableFuture<List<SquadInfo>> findPage(int offset, int count, SquadComparator comparator) {
        String order = getOrder(comparator);
        if (order == null) return CompletableFuture.completedFuture(Collections.emptyList());

        return Database.connection()
                .queryAsync("SELECT * FROM members_squad ORDER BY " + order + " LIMIT ? OFFSET ?", count, offset)
                .thenApply(results -> results.stream().map(SquadRepository::toSquadInfo).collect(Collectors.toList()));
    }

    /**
     * SQL order of a list. The text only contains constants: it is safe to add it to a request.
     */
    private static String getOrder(SquadComparator comparator) {
        switch (comparator) {
            case RANDOM:
                return "RAND()";
            case LEVELS:
                return "squad_level DESC";
            case BANK:
                return "squad_solde DESC";
            default:
                return null;
        }
    }

    private static SquadInfo toSquadInfo(SQLRow row) {
        return new SquadInfo(row.getColumn("squad_id").getInt(), row.getColumn("squad_xp").getInt(),
                row.getColumn("squad_name").getString(), row.getColumn("squad_data").getString(), row.getColumn("squad_solde").getString(),
                row.getColumn("squad_parameters").getString(), row.getColumn("squad_description").getString());
    }

    private static SQLManager<SquadTemplate, Long> squads() {
        return Database.table(SquadTemplate.class);
    }
}
