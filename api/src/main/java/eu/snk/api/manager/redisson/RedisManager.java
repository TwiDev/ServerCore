/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.redisson;

import eu.snk.api.drivers.Drivers;
import eu.snk.api.drivers.redisson.RedissonConnection;
import eu.snk.api.manager.DriverManager;
import eu.snk.api.manager.redisson.data.RedisValue;
import lombok.Getter;
import org.redisson.api.RedissonClient;

import java.util.concurrent.TimeUnit;

/** Reads and writes single values in Redis, without template. */
public class RedisManager extends DriverManager<RedissonConnection> {
    /** Redisson client. */
    @Getter private final RedissonClient client;

    /**
     * Construct redis manager.
     *
     * @param driver connection
     */
    public RedisManager(Drivers<RedissonConnection> driver) {
        super(driver);

        this.client = this.getDriver().get().getRedissonClient();
    }

    /**
     * Update key with Redis Value.
     *
     * @param key name
     * @param redisValue object
     */
    public void setKey(String key, RedisValue<?> redisValue) {
        this.getClient().getBucket(key).set(redisValue.get());

        if (redisValue.isExpire()) this.getClient().getBucket(key).expire(redisValue.getExpire(), TimeUnit.SECONDS);
    }

    /**
     * Get value of a redis key.
     *
     * @param key name
     * @return Redis Value
     */
    public RedisValue<?> get(String key) {
        return new RedisValue<>().set(this.getClient().getBucket(key).get());
    }

    /**
     * Get value of a redis key.
     *
     * @param key name
     * @return object
     */
    public Object getObject(String key) {
        return this.getClient().getBucket(key).get();
    }

    /**
     * Update a redis key with custom value.
     *
     * @param key name
     * @param value new value
     * @param <T> type of value
     * @return value
     */
    public <T> T set(String key, T value) {
        this.getClient().getBucket(key).set(value);

        return value;
    }
}
