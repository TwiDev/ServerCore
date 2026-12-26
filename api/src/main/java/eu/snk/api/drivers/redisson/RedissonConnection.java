/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.drivers.redisson;

import eu.snk.api.drivers.Driver;
import eu.snk.api.drivers.DriverConfig;
import eu.snk.api.drivers.DriverType;
import eu.snk.api.environment.EnvVar;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.codec.JsonJacksonCodec;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;

/**
 * Connection to a Redis server. The values are stored as JSON.
 */
@Driver.DriverInfo(type = DriverType.REDISSON)
public class RedissonConnection extends Driver {
    private static final int THREADS = 8;

    private RedissonClient connection;

    /**
     * Connect to the Redis server.
     *
     * @param driverConfig address and password. The password is optional
     */
    public RedissonConnection(DriverConfig driverConfig) {
        super(driverConfig);

        this.initConnection();
    }

    @Override
    public void initConnection() {
        DriverConfig settings = this.getDriverConfig();

        Config config = new Config();
        config.setCodec(new JsonJacksonCodec());
        config.setThreads(THREADS);
        config.setNettyThreads(THREADS);

        SingleServerConfig server = config.useSingleServer();
        server.setAddress("redis://" + settings.getString(EnvVar.REDIS_HOST) + ":" + settings.getString(EnvVar.REDIS_PORT));
        server.setDatabase(0);
        if (settings.has(EnvVar.REDIS_PASSWORD)) {
            server.setPassword(settings.getString(EnvVar.REDIS_PASSWORD));
        }

        this.connection = Redisson.create(config);
    }

    @Override
    public void closeConnection() {
        connection.shutdown();
    }

    /** {@return the Redisson client, used to read and write the data} */
    public RedissonClient getRedissonClient() {
        return connection;
    }
}
