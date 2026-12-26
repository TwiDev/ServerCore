/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.redisson.template;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import eu.snk.api.data.utils.DataType;
import eu.snk.api.drivers.Driver;
import eu.snk.api.drivers.DriverConfig;
import eu.snk.api.drivers.DriverType;
import eu.snk.api.drivers.Drivers;
import eu.snk.api.drivers.redisson.RedissonConnection;
import eu.snk.api.drivers.sql.SQLConnection;
import eu.snk.api.manager.sql.SQLManager;
import eu.snk.api.manager.sql.templates.SQLTemplate;
import lombok.Getter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks that the data goes from MySQL to Redis, then from Redis to MySQL.
 */
class RedissonTemplateTest {
    private final FakeRedisson redis = new FakeRedisson();

    private Drivers<SQLConnection> sql;

    @BeforeEach
    void createDatabase() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:mem:redis;MODE=MySQL;DATABASE_TO_LOWER=TRUE");

        this.sql = new Drivers<>(new SQLConnection(new DriverConfig(DriverType.MYSQL), new HikariDataSource(config)));
        sql.get().update("CREATE TABLE soldiers (soldier_id VARCHAR(36) PRIMARY KEY, soldier_name VARCHAR(64), soldier_kills INT, "
                + "soldier_items VARCHAR(255))");
    }

    @AfterEach
    void deleteDatabase() {
        sql.get().update("DROP TABLE soldiers");
        sql.get().closeConnection();
    }

    private RedissonTemplate<SoldierRedis> template() {
        return new RedissonTemplate<>(SoldierRedis.class, "levi", new Drivers<>(new FakeConnection(redis.client())), null);
    }

    private SoldierTemplate read() {
        return new SQLManager<SoldierTemplate, String>(sql, SoldierTemplate.class).findOrCreate("levi");
    }

    /**
     * The rows are saved on another thread.
     */
    private void waitForKills(long kills) throws InterruptedException {
        for (int i = 0; i < 100 && read().getKills() != kills; i++) {
            Thread.sleep(20);
        }

        assertEquals(kills, read().getKills());
    }

    @Test
    void copiesTheRowIntoRedis() {
        RedissonTemplate<SoldierRedis> template = template().setupModel(read());

        assertEquals("none", template.getString(SoldierRedis.SOLDIER_NAME));
        assertEquals("none", redis.data.get("player/levi/soldier_name"));
        assertEquals(0L, redis.data.get("player/levi/soldier_kills"));
        assertEquals("blade", template.getHashMap(SoldierRedis.SOLDIER_ITEMS).readAllMap().get("hand"));
    }

    @Test
    void savesTheChangesAndClearsRedis() throws InterruptedException {
        RedissonTemplate<SoldierRedis> template = template().setupModel(read());
        // A name made of digits must stay a text
        template.setString(SoldierRedis.SOLDIER_NAME, "104");
        template.setLong(SoldierRedis.SOLDIER_KILLS, 58);

        template.clearCache(sql);

        waitForKills(58);
        assertEquals("104", read().getName());
        assertEquals("{\"m\":{\"hand\":\"blade\"}}", read().getItems());
        assertTrue(redis.data.isEmpty());
    }

    @Test
    void savesDataLoadedByAnotherServer() throws InterruptedException {
        template().setupModel(read()).setLong(SoldierRedis.SOLDIER_KILLS, 12);

        template().setupCache(SoldierTemplate.class).saveData(sql);

        waitForKills(12);
    }

    @Test
    void keepsTheRowWhenNothingIsLoaded() throws InterruptedException {
        read();

        template().setupCache(SoldierTemplate.class).saveData(sql);
        Thread.sleep(100);

        assertEquals("{\"m\":{\"hand\":\"blade\"}}", read().getItems());
    }

    @Test
    void doesNotCreateUnloadedValues() {
        template().setString(SoldierRedis.SOLDIER_NAME, "Levi");

        assertTrue(redis.data.isEmpty());
    }

    @RedissonTemplate.RedisKey(type = DataType.PLAYER) enum SoldierRedis { SOLDIER_NAME, SOLDIER_KILLS, SOLDIER_ITEMS }

    @Getter
    public static class SoldierTemplate extends SQLTemplate {
        @SQLColumn(columnName = "soldier_name") private String name = "none";

        @SQLColumn(columnName = "soldier_kills") private long kills = 0;

        @SQLColumn(columnName = "soldier_items", isMap = true) private String items = "{\"m\":{\"hand\":\"blade\"}}";

        public SoldierTemplate() {
            super("soldier_id", "soldiers");
        }
    }

    @Driver.DriverInfo(type = DriverType.REDISSON)
    private static class FakeConnection extends RedissonConnection {
        private final RedissonClient client;

        FakeConnection(RedissonClient client) {
            super(new DriverConfig(DriverType.REDISSON));
            this.client = client;
        }

        @Override
        public void initConnection() {
            // No connection
        }

        @Override
        public RedissonClient getRedissonClient() {
            return client;
        }
    }
}
