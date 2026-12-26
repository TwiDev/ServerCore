/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.redisson.data;

/**
 * Value stored in Redis, which may be deleted after some time.
 *
 * @param <T> type of the value
 */
public class RedisValue<T> {
    private long expire = -1;

    private T object;

    /**
     * Get the value.
     *
     * @return value
     */
    public T get() {
        return object;
    }

    /**
     * Set new value.
     *
     * @param v new value (Type T)
     * @return new Redis Value (this)
     */
    public RedisValue<T> set(T v) {
        this.object = v;

        return this;
    }

    /**
     * Get key expire time.
     *
     * @return expire time
     */
    public long getExpire() {
        return expire;
    }

    /**
     * Set new key expire time.
     *
     * @param expire time (In seconds)
     * @return new Redis Value (this)
     */
    public RedisValue<T> setExpire(long expire) {
        this.expire = expire;

        return this;
    }

    /**
     * Check if the redis value have an expiry time.
     *
     * @return boolean
     */
    public boolean isExpire() {
        return expire != -1;
    }
}
