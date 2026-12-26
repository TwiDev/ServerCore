/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.drivers.sql;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import eu.snk.api.drivers.Driver;
import eu.snk.api.drivers.DriverConfig;
import eu.snk.api.drivers.DriverType;
import eu.snk.api.environment.EnvVar;
import eu.snk.api.scheduler.Scheduler;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

/**
 * Connection to the MySQL database, with a pool of connections (HikariCP).
 *
 * <p>Every request goes through this class and follows the same rules:
 * <ul>
 *   <li>the values are always sent as parameters ({@code ?}), never written in the SQL text, which prevents SQL injections;</li>
 *   <li>the connection, the statement and the result are always given back to the pool;</li>
 *   <li>an SQL error is logged with its request, and an empty result is returned. A database problem never stops the server.</li>
 * </ul>
 *
 * <p>The {@code Async} methods run on another thread. They must be used from the main thread of a game server, which cannot wait for
 * the database.
 *
 * @see eu.snk.api.manager.sql.SQLManager to read and write objects instead of rows
 */
@Driver.DriverInfo(type = DriverType.MYSQL)
public class SQLConnection extends Driver {
    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";

    /** MySQL error raised when a column already exists. It is expected when a plugin adds its own columns at each start. */
    private static final int DUPLICATE_COLUMN_ERROR = 1060;

    private HikariDataSource pool;

    /**
     * Connect to the database.
     *
     * @param driverConfig address and credentials
     */
    public SQLConnection(DriverConfig driverConfig) {
        super(driverConfig);

        this.initConnection();
    }

    /**
     * Use an existing pool of connections.
     *
     * @param driverConfig configuration of the pool
     * @param pool opened pool
     */
    public SQLConnection(DriverConfig driverConfig, HikariDataSource pool) {
        super(driverConfig);

        this.pool = pool;
    }

    @Override
    public void initConnection() {
        DriverConfig settings = this.getDriverConfig();

        HikariConfig config = new HikariConfig();
        config.setDriverClassName(JDBC_DRIVER);
        config.setJdbcUrl("jdbc:mysql://" + settings.getString(EnvVar.SQL_HOST) + ":" + settings.getString(EnvVar.SQL_PORT) + "/"
                + settings.getString(EnvVar.SQL_DATABASE));
        config.setUsername(settings.getString(EnvVar.SQL_USERNAME));
        config.setPassword(settings.getString(EnvVar.SQL_PASSWORD));

        // Keep the prepared statements in memory
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        // Renew the connections before the database closes them
        config.setMinimumIdle(0);
        config.setConnectionTimeout(30_000);
        config.setIdleTimeout(35_000);
        config.setMaxLifetime(45_000);

        this.pool = new HikariDataSource(config);
        this.logs.info("Connected to MySQL with HikariCP!");
    }

    /** {@return if the pool is opened} */
    public boolean isConnected() {
        return pool != null && !pool.isClosed();
    }

    @Override
    public void closeConnection() {
        if (pool != null) pool.close();
    }

    /** {@return the pool of connections, for the requests which are not covered by this class} */
    public HikariDataSource getPool() {
        return pool;
    }

    /**
     * Execute a request and copy every row in memory.
     *
     * @param sql request, with {@code ?} in place of the values
     * @param parameters values of the request, in order
     * @return the rows, empty if there is no result or if the request failed
     */
    public SQLResults query(String sql, Object... parameters) {
        return execute(sql, parameters, false, statement -> {
            try (ResultSet resultSet = statement.executeQuery()) {
                return SQLResults.read(resultSet);
            }
        }).orElseGet(SQLResults::empty);
    }

    /**
     * Execute a request and turn every row into an object.
     *
     * @param sql request, with {@code ?} in place of the values
     * @param mapper builds an object from a row
     * @param parameters values of the request, in order
     * @param <T> type of the objects
     * @return the objects, empty if there is no result or if the request failed
     */
    public <T> List<T> queryList(String sql, RowMapper<T> mapper, Object... parameters) {
        return execute(sql, parameters, false, statement -> {
            List<T> objects = new ArrayList<>();
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    objects.add(mapper.map(resultSet));
                }
            }
            return objects;
        }).orElseGet(ArrayList::new);
    }

    /**
     * Execute a request on another thread.
     *
     * @param sql request, with {@code ?} in place of the values
     * @param parameters values of the request, in order
     * @return the future rows
     */
    public CompletableFuture<SQLResults> queryAsync(String sql, Object... parameters) {
        return Scheduler.supply(() -> query(sql, parameters));
    }

    /**
     * Execute an {@code UPDATE}, a {@code DELETE} or any request without result.
     *
     * @param sql request, with {@code ?} in place of the values
     * @param parameters values of the request, in order
     * @return the number of modified rows, 0 if the request failed
     */
    public int update(String sql, Object... parameters) {
        return execute(sql, parameters, false, PreparedStatement::executeUpdate).orElse(0);
    }

    /**
     * Execute an {@code UPDATE}, a {@code DELETE} or any request without result on another thread.
     *
     * @param sql request, with {@code ?} in place of the values
     * @param parameters values of the request, in order
     * @return the future number of modified rows
     */
    public CompletableFuture<Integer> updateAsync(String sql, Object... parameters) {
        return Scheduler.supply(() -> update(sql, parameters));
    }

    /**
     * Execute an {@code INSERT}.
     *
     * @param sql request, with {@code ?} in place of the values
     * @param parameters values of the request, in order
     * @return the key generated by the database ({@code AUTO_INCREMENT}), if there is one
     */
    public Optional<Object> insert(String sql, Object... parameters) {
        return execute(sql, parameters, true, statement -> {
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                return keys.next() ? keys.getObject(1) : null;
            }
        });
    }

    /**
     * Borrow a connection, execute a request and log the errors. The result is empty if the request failed.
     */
    private <T> Optional<T> execute(String sql, Object[] parameters, boolean returnKeys, StatementAction<T> action) {
        try (Connection connection = pool.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql, returnKeys ? Statement.RETURN_GENERATED_KEYS : Statement.NO_GENERATED_KEYS)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, toJdbcValue(parameters[i]));
            }

            return Optional.ofNullable(action.run(statement));
        } catch (SQLException e) {
            if (e.getErrorCode() != DUPLICATE_COLUMN_ERROR) {
                this.logs.log(Level.SEVERE, "SQL error, request: " + sql + ", number of parameters: " + parameters.length, e);
            }

            return Optional.empty();
        }
    }

    /**
     * The JDBC driver does not know these types: they are stored as text.
     */
    private static Object toJdbcValue(Object value) {
        return value instanceof UUID || value instanceof Enum<?> ? value.toString() : value;
    }

    /**
     * What to do with a prepared statement once its parameters are set.
     */
    @FunctionalInterface
    private interface StatementAction<T> {
        /**
         * Execute the statement and read its result.
         *
         * @param statement statement whose parameters are set
         * @return the result, or null
         */
        T run(PreparedStatement statement) throws SQLException;
    }
}
