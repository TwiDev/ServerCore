/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database;

import eu.snk.api.SnkAPI;
import eu.snk.api.drivers.sql.SQLConnection;
import eu.snk.api.manager.sql.SQLManager;
import eu.snk.api.manager.sql.templates.SQLPlaceHolder;
import eu.snk.api.manager.sql.templates.SQLTemplate;
import eu.snk.common.database.repository.PlayerRepository;
import eu.snk.common.database.repository.RelationshipRepository;
import eu.snk.common.database.repository.SanctionRepository;
import eu.snk.common.database.repository.ServerRepository;
import eu.snk.common.database.repository.SquadRepository;

/**
 * Entry point to the MySQL database.
 *
 * <p>Every request of the project is in one of these repositories, so the other classes never write SQL:
 *
 * <pre>{@code
 * Optional<PlayerTemplate> player = Database.players().findByName("TwiDev");
 * Database.relationships().delete(relationshipId);
 * }</pre>
 *
 * <p>The database only contains the durable data. The live data of the network is in Redis, see {@link eu.snk.common.redis.Redis}.
 */
public final class Database {
    private static final PlayerRepository PLAYERS = new PlayerRepository();

    private static final SanctionRepository SANCTIONS = new SanctionRepository();

    private static final RelationshipRepository RELATIONSHIPS = new RelationshipRepository();

    private static final SquadRepository SQUADS = new SquadRepository();

    private static final ServerRepository SERVERS = new ServerRepository();

    private Database() {}

    /** {@return the players, their game profiles, their money and their nickname} */
    public static PlayerRepository players() {
        return PLAYERS;
    }

    /** {@return the bans, mutes, kicks and warnings} */
    public static SanctionRepository sanctions() {
        return SANCTIONS;
    }

    /** {@return the friends and the friend requests} */
    public static RelationshipRepository relationships() {
        return RELATIONSHIPS;
    }

    /** {@return the squads} */
    public static SquadRepository squads() {
        return SQUADS;
    }

    /** {@return the running servers} */
    public static ServerRepository servers() {
        return SERVERS;
    }

    /** {@return the connection to the database} */
    public static SQLConnection connection() {
        return SnkAPI.get().getSQLDriver().get();
    }

    /**
     * Read and write a table.
     *
     * @param template description of the table
     * @param <E> description of the table
     * @param <K> type of the primary key
     * @return the manager of the table
     */
    public static <E extends SQLTemplate, K> SQLManager<E, K> table(Class<E> template) {
        return table(template, null);
    }

    /**
     * Read and write a table, with values for the new rows.
     *
     * @param template description of the table
     * @param placeHolder values used to fill the new rows
     * @param <E> description of the table
     * @param <K> type of the primary key
     * @return the manager of the table
     */
    public static <E extends SQLTemplate, K> SQLManager<E, K> table(Class<E> template, SQLPlaceHolder placeHolder) {
        return new SQLManager<>(SnkAPI.get().getSQLDriver(), template, placeHolder);
    }
}
