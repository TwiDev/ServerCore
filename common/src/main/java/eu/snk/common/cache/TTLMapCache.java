/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.cache;

import eu.snk.api.SnkAPI;
import eu.snk.api.drivers.Drivers;
import eu.snk.api.drivers.redisson.RedissonConnection;
import lombok.Getter;
import org.redisson.api.RListMultimap;
import org.redisson.api.RMapCache;
import org.redisson.api.RedissonClient;
import org.redisson.api.map.event.EntryExpiredListener;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Map shared in Redis, where a key has several values and each value disappears after some time.
 *
 * @param <K> type of the keys
 * @param <V> type of the values
 */
public abstract class TTLMapCache<K, V> {
    private static final String BUCKET_SEPARATOR = ":";

    private final RListMultimap<K, V> valuesMap;
    private final RMapCache<V, Long> expireMap;

    /** Time to live of a value, in seconds. */
    @Getter private final long defaultTTL;

    private final RedissonClient client;

    private boolean exists = false;

    /**
     * Use the main connection to Redis.
     *
     * @param bucket key of the map in Redis
     * @param defaultTTL time to live of a value, in seconds
     */
    public TTLMapCache(String bucket, long defaultTTL) {
        this(bucket, defaultTTL, SnkAPI.get().getRedissonDriver());
    }

    /**
     * Use a given connection to Redis.
     *
     * @param bucket key of the map in Redis
     * @param defaultTTL time to live of a value, in seconds
     * @param redissonDriver connection to Redis
     */
    public TTLMapCache(String bucket, long defaultTTL, Drivers<RedissonConnection> redissonDriver) {
        this.defaultTTL = defaultTTL;

        this.client = redissonDriver.get().getRedissonClient();

        this.valuesMap = client.getListMultimap(bucket);
        this.expireMap = client.getMapCache(bucket + BUCKET_SEPARATOR + "expire");

        this.initListener();
    }

    /** Be told by Redis when a value disappears. */
    public void initListener() {
        if (exists) return;

        expireMap.addListener((EntryExpiredListener<V, Long>) entryEvent -> {
            List<K> keys = new ArrayList<>();

            valuesMap.entries()
                    .stream()
                    .filter(entry -> entry.getValue().equals(entryEvent.getKey()))
                    .forEach(entry -> keys.add(entry.getKey()));

            this.onRemove(entryEvent.getKey(), RemoveCacheReason.EXPIRED);

            keys.forEach(k -> valuesMap.remove(k, entryEvent.getKey()));
        });

        this.exists = true;
    }

    /**
     * Called when a value is removed.
     *
     * @param value removed value
     * @param removeCacheReason why it was removed
     */
    public abstract void onRemove(V value, RemoveCacheReason removeCacheReason);

    /**
     * Add a value with the default time to live.
     *
     * @param key key of the value
     * @param value value to add
     */
    public void put(K key, V value) {
        this.put(key, value, defaultTTL, TimeUnit.SECONDS);
    }

    /**
     * Add a value, or give more time to an existing one.
     *
     * @param key key of the value
     * @param value value to add
     * @param ttl time to live
     * @param timeUnit unit of the time to live
     */
    public void put(K key, V value, long ttl, TimeUnit timeUnit) {
        if (!valuesMap.containsEntry(key, value)) valuesMap.put(key, value);
        expireMap.remove(value);

        expireMap.put(value, 0L, ttl, timeUnit, ttl, timeUnit);
    }

    /**
     * Remove a value from a key.
     *
     * @param key key of the value
     * @param value value to remove
     */
    public void remove(K key, V value) {
        valuesMap.remove(key, value);
        expireMap.remove(value);

        this.onRemove(value, RemoveCacheReason.REMOVED);
    }

    /**
     * Remove a value from every key.
     *
     * @param value value to remove
     */
    public void remove(V value) {
        valuesMap.entries()
                .stream()
                .filter(entry -> entry.getValue().equals(value))
                .forEach(entry -> valuesMap.remove(entry.getKey(), value));

        expireMap.remove(value);

        this.onRemove(value, RemoveCacheReason.REMOVED_ALL);
    }

    /**
     * Check if a key has a value.
     *
     * @param key key to read
     * @param value expected value
     * @return if the value is present
     */
    public boolean contains(K key, V value) {
        return valuesMap.containsEntry(key, value) && expireMap.containsKey(value);
    }

    /**
     * Check if a value is present, whatever its key.
     *
     * @param value expected value
     * @return if the value is present
     */
    public boolean contains(V value) {
        return valuesMap.containsValue(value);
    }

    /**
     * Check if a key has values.
     *
     * @param key key to read
     * @return if there is at least one value
     */
    public boolean containsKey(K key) {
        return valuesMap.containsKey(key);
    }

    /**
     * Read the values of a key.
     *
     * @param key key to read
     * @return the values, empty if there is none
     */
    public List<V> get(K key) {
        if (containsKey(key)) {
            return valuesMap.get(key);
        }

        return new ArrayList<>();
    }

    /** {@return the values in Redis, by key} */
    public RListMultimap<K, V> getValuesMap() {
        return valuesMap;
    }

    /** Remove every value. */
    public void destroy() {
        this.expireMap.forEach((v, aLong) -> this.onRemove(v, RemoveCacheReason.EXPIRED));
        this.expireMap.clear();
        this.valuesMap.clear();
    }
}
