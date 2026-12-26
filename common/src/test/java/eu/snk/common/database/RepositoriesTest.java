/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.database;

import com.google.gson.Gson;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import eu.snk.api.drivers.DriverConfig;
import eu.snk.api.drivers.DriverType;
import eu.snk.api.drivers.Drivers;
import eu.snk.api.drivers.sql.SQLConnection;
import eu.snk.api.moderators.Actions;
import eu.snk.api.moderators.ModLogs;
import eu.snk.api.moderators.Sanction;
import eu.snk.api.moderators.SanctionType;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.servers.utils.ServerIP;
import eu.snk.api.squad.SquadComparator;
import eu.snk.api.squad.SquadInfo;
import eu.snk.common.database.model.PlayerTemplate;
import eu.snk.common.database.model.RelationshipTemplate;
import eu.snk.common.players.NetworkOfflinePlayer;
import eu.snk.common.players.ProfileData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs every repository on the tables of {@code schema.sql}.
 *
 * <p>The tests use an in-memory database. Another one can be given with {@code -Dsnk.test.jdbc=jdbc:mysql://...}: its tables are
 * deleted!
 */
class RepositoriesTest {
    private static final List<String> TABLES =
            List.of("members", "members_wallet", "member_nameable", "members_relationships", "members_data", "members_job", "members_squad",
                    "moderator", "moderators_logs", "sanction", "servers_list", "swiftlogin_profiles");

    private static final UUID EREN = UUID.randomUUID();

    private static final UUID MIKASA = UUID.randomUUID();

    private SQLConnection connection;

    @BeforeEach
    void createDatabase() throws IOException {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(
                System.getProperty("snk.test.jdbc", "jdbc:h2:mem:snk;MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE"));

        this.connection = new SQLConnection(new DriverConfig(DriverType.MYSQL), new HikariDataSource(config));
        dropTables();
        for (String request : readSchema().split(";")) {
            if (!request.isBlank()) connection.update(request);
        }
        connection.update("CREATE TABLE swiftlogin_profiles (recentName VARCHAR(16), recentAddress VARCHAR(45))");

        new TestAPI(new Drivers<>(connection));
    }

    @AfterEach
    void deleteDatabase() {
        dropTables();
        connection.closeConnection();
    }

    private void dropTables() {
        TABLES.forEach(table -> connection.update("DROP TABLE IF EXISTS " + table));
    }

    private static String readSchema() throws IOException {
        try (InputStream schema = RepositoriesTest.class.getResourceAsStream("/database/schema.sql")) {
            return new String(schema.readAllBytes(), StandardCharsets.UTF_8).replaceAll("--[^\\n]*", "");
        }
    }

    @Test
    void createsPlayerOnFirstConnection() {
        PlayerTemplate player = Database.players().findOrCreate(EREN, "Eren");

        assertTrue(player.isExists());
        assertEquals("none", player.getScad());
        assertEquals(EREN.toString(), Database.players().findByName("Eren").orElseThrow().getUuid().getValue());
        assertEquals("Eren", Database.players().findName(EREN).orElseThrow());
        assertEquals("Eren", Database.players().findNameAsync(EREN).join().orElseThrow());
        assertTrue(Database.players().findName(MIKASA).isEmpty());
    }

    @Test
    void keepsThePlayerOnTheNextConnections() {
        Database.players().findOrCreate(EREN, "Eren").set("member_power", 50).join();

        assertEquals(50, Database.players().findOrCreate(EREN, "Eren").getPower());
    }

    @Test
    void findsTheOwnerOfAProfile() {
        PlayerTemplate player = Database.players().findOrCreate(EREN, "Eren");
        UUID profileId = new Gson().fromJson(player.getProfiles(), ProfileData.class).getProfiles().get(0).getUuid();

        assertEquals("Eren", Database.players().findByProfile(profileId).orElseThrow().getName().getValue());
        assertTrue(Database.players().findByProfile(UUID.randomUUID()).isEmpty());
    }

    @Test
    void createsTheDataOfAProfile() {
        assertEquals(EREN.toString(), Database.players().findProfileData(EREN).getPrimaryValue());
        assertEquals(EREN.toString(), Database.players().findJobs(EREN).getPrimaryValue());
        assertEquals(100, Database.players().findWallet(EREN).getCoins());
        assertEquals("none", Database.players().findNickname(EREN).getNickname());
        assertEquals("false", Database.players().findModerator(EREN).getVanish());
    }

    @Test
    void findsAccountsWithTheSameAddress() {
        connection.update("INSERT INTO swiftlogin_profiles VALUES (?, ?)", "Eren", "127.0.0.1");

        assertEquals(List.of("Eren"), Database.players().findNamesByAddress("127.0.0.1"));
    }

    @Test
    void managesFriends() {
        NetworkOfflinePlayer eren = new NetworkOfflinePlayer(Database.players().findOrCreate(EREN, "Eren"), false);
        NetworkOfflinePlayer mikasa = new NetworkOfflinePlayer(Database.players().findOrCreate(MIKASA, "Mikasa"), false);

        RelationshipTemplate request = Database.relationships().findOrCreate(eren, mikasa);
        assertFalse(request.isAccepted());
        assertEquals(request.getId(), Database.relationships().findOrCreate(eren, mikasa).getId(), "the request is not sent twice");

        assertTrue(Database.relationships().findRequest(EREN, MIKASA).isPresent());
        assertTrue(Database.relationships().findRequest(MIKASA, EREN).isEmpty(), "Mikasa did not send a request");
        assertTrue(Database.relationships().findBetween(MIKASA, EREN).isPresent());
        assertEquals(1, Database.relationships().findByMember(MIKASA).size());

        request.set("relationship_type", RelationshipTemplate.FRIENDS).join();
        assertTrue(Database.relationships().find(request.getId()).orElseThrow().isAccepted());

        Database.relationships().delete(request.getId());
        assertTrue(Database.relationships().find(request.getId()).isEmpty());
    }

    @Test
    void sortsSquads() {
        Database.squads().findOrCreate("Garnison").set("squad_solde", 10).join();
        Database.squads().findOrCreate("Exploration").set("squad_solde", 50).join();
        Database.squads().findOrCreate("Brigades").set("squad_solde", 30).join();

        assertEquals(List.of("Exploration", "Brigades"), names(0, 2, SquadComparator.BANK));
        assertEquals(List.of("Garnison"), names(2, 2, SquadComparator.BANK));
        assertEquals(3, names(0, 10, SquadComparator.RANDOM).size());
        assertTrue(names(0, 10, SquadComparator.TITANS).isEmpty(), "not stored in the database");

        assertTrue(Database.squads().exists("Garnison"));
        assertFalse(Database.squads().exists("Inconnue"));
        assertTrue(Database.squads().findByName("Inconnue").isEmpty());
    }

    private static List<String> names(int offset, int count, SquadComparator comparator) {
        return Database.squads().findPage(offset, count, comparator).join().stream().map(SquadInfo::getName).collect(Collectors.toList());
    }

    @Test
    void registersServers() {
        ServerIP address = new ServerIP("127.0.0.1", 25565);
        long id = ((Number) Database.servers().findOrCreate("Main-1", SnkServerType.MAIN, 100, address).getPrimaryValue()).longValue();

        assertEquals(
                id, ((Number) Database.servers().findOrCreate("Main-1", SnkServerType.MAIN, 100, address).getPrimaryValue()).longValue());

        Database.servers().delete(id);
        assertTrue(connection.query("SELECT * FROM servers_list").isEmpty());
    }

    @Test
    void readsSanctions() {
        connection.update("INSERT INTO sanction (targetID, authorID, sanctionType, reason, endTS, sanctionTS) VALUES (?, ?, ?, ?, ?, ?)",
                EREN, MIKASA, SanctionType.MUTE, "Insultes", "-1", Timestamp.valueOf("2024-05-01 12:30:00"));
        connection.update("INSERT INTO sanction (targetID, authorID, sanctionType, reason, endTS) VALUES (?, ?, ?, ?, ?)", EREN, MIKASA,
                SanctionType.BAN, "Triche", "-1");

        List<Sanction.SanctionModel> sanctions = Database.sanctions().findByTarget(EREN);
        assertEquals(2, sanctions.size());
        assertEquals("Triche", sanctions.get(0).getReason(), "most recent first");
        assertEquals(Timestamp.valueOf("2024-05-01 12:30:00").getTime(), sanctions.get(1).getCreationTS());
        assertTrue(sanctions.get(0).isEffective());

        sanctions.get(0).set("canceller", MIKASA).join();
        assertEquals(MIKASA, Database.sanctions().findByTarget(EREN).get(0).getCanceller());
        assertFalse(Database.sanctions().findByTarget(EREN).get(0).isEffective());
    }

    @Test
    void savesModeratorLogs() {
        ModLogs log = new ModLogs(MIKASA, "7j", "Triche", Actions.BAN);

        assertEquals(Actions.BAN, log.getAction());
        assertEquals("Triche", log.getReason());
        assertTrue(log.getTime() > 0);
    }
}
