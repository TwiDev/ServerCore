/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.sql;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import eu.snk.api.drivers.DriverConfig;
import eu.snk.api.drivers.DriverType;
import eu.snk.api.drivers.Drivers;
import eu.snk.api.drivers.sql.SQLConnection;
import eu.snk.api.manager.sql.templates.SQLPlaceHolder;
import eu.snk.api.manager.sql.templates.SQLTemplate;
import eu.snk.api.manager.sql.templates.SQLValue;
import eu.snk.api.manager.sql.templates.models.DefaultsHolders;
import lombok.Getter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the real requests on an in-memory database.
 */
class SQLManagerTest {
    private Drivers<SQLConnection> driver;

    @BeforeEach
    void createDatabase() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:mem:test;MODE=MySQL;DATABASE_TO_LOWER=TRUE");

        this.driver = new Drivers<>(new SQLConnection(new DriverConfig(DriverType.MYSQL), new HikariDataSource(config)));
        driver.get().update("CREATE TABLE cities (city_id INT AUTO_INCREMENT PRIMARY KEY, city_name VARCHAR(64) UNIQUE, "
                + "city_walls INT, city_open TINYINT, city_motto VARCHAR(64), city_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
    }

    @AfterEach
    void deleteDatabase() {
        driver.get().update("DROP TABLE cities");
        driver.get().closeConnection();
    }

    private SQLManager<CityTemplate, Integer> cities(String name) {
        return new SQLManager<>(driver, CityTemplate.class, new SQLPlaceHolder(DefaultsHolders.ID, name));
    }

    @Test
    void createsRowWithDefaultValues() {
        CityTemplate city = cities("Trost").findOrCreate();

        assertTrue(city.isExists());
        assertEquals(1, city.getPrimaryValue());
        assertEquals("Trost", city.getName().getValue());
        assertEquals(3, city.getWalls());
        assertTrue(city.isOpen());
        assertNotNull(city.getDate(), "filled by the database");
    }

    @Test
    void doesNotCreateTheSameRowTwice() {
        Object id = cities("Trost").findOrCreate().getPrimaryValue();

        assertEquals(id, cities("Trost").findOrCreate().getPrimaryValue());
        assertEquals(1, cities(null).findAll().size());
    }

    @Test
    void readsEveryRowIntoItsOwnObject() {
        cities("Trost").insert();
        cities("Shiganshina").insert();

        SQLManager<CityTemplate, Integer> manager = cities(null);
        CityTemplate first = manager.find(1).orElseThrow();
        CityTemplate second = manager.find(2).orElseThrow();

        assertNotSame(first, second);
        assertEquals("Trost", first.getName().getValue());
        assertEquals("Shiganshina", second.getName().getValue());
    }

    @Test
    void neverExecutesTheValues() {
        String name = "l'attaque'; DROP TABLE cities; --";
        cities(name).insert();

        assertEquals(name, cities(null).findFirst("WHERE city_name = ?", name).orElseThrow().getName().getValue());
    }

    @Test
    void updatesSeveralColumnsWithOneRequest() {
        CityTemplate city = cities("Trost").insert();

        int rows = city.setAll(Map.of("city_walls", "5", "city_open", false, "unknown_column", 1)).join();

        assertEquals(1, rows);
        assertEquals(5, city.getWalls(), "text converted to a number");

        CityTemplate saved = cities(null).find(1).orElseThrow();
        assertEquals(5, saved.getWalls());
        assertFalse(saved.isOpen());
    }

    @Test
    void savesNumbersIntoTextColumns() {
        cities("Trost").insert().set("city_motto", 12345).join();

        assertEquals("12345", cities(null).find(1).orElseThrow().getMotto());
    }

    @Test
    void keepsDefaultValueOfEmptyNumbers() {
        driver.get().update("INSERT INTO cities (city_name, city_walls) VALUES (?, NULL)", "Ragako");

        assertEquals(3, cities(null).find(1).orElseThrow().getWalls());
    }

    @Test
    void deletesRow() {
        cities("Trost").insert();

        assertTrue(cities(null).delete(1));
        assertFalse(cities(null).delete(1));
        assertTrue(cities(null).find(1).isEmpty());
    }

    @Test
    void returnsNothingWhenARequestFails() {
        assertTrue(driver.get().query("SELECT * FROM unknown_table").isEmpty());
        assertEquals(0, driver.get().update("UPDATE unknown_table SET a = 1"));
    }

    @Test
    void refusesToSaveARowWhichIsNotInTheDatabase() {
        CityTemplate city = new CityTemplate();
        city.load();

        assertThrows(IllegalStateException.class, () -> city.set("city_walls", 1));
    }

    @Getter
    public static class CityTemplate extends SQLTemplate {
        @SQLColumn(columnName = "city_name", primaryColumn = true) private SQLValue<String> name = new SQLValue<>(DefaultsHolders.ID);

        @SQLColumn(columnName = "city_walls") private long walls = 3;

        @SQLColumn(columnName = "city_open") private boolean open = true;

        @SQLColumn(columnName = "city_motto") private String motto = "none";

        @SQLColumn(columnName = "city_date", generated = true) private Object date;

        public CityTemplate() {
            super("city_id", "cities");
        }
    }
}
