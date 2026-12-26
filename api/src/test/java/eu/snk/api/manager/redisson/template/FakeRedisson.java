/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.redisson.template;

import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * In-memory replacement of Redis, with only the operations used by {@link RedissonTemplate}.
 */
final class FakeRedisson {
    final Map<String, Object> data = new HashMap<>();

    RedissonClient client() {
        return proxy(RedissonClient.class, (proxy, method, args) -> {
            String key = (String) args[0];

            switch (method.getName()) {
                case "getBucket":
                    return proxy(RBucket.class, (p, operation, values) -> value(key, operation.getName(), values));
                case "getAtomicLong":
                    return proxy(RAtomicLong.class, (p, operation, values) -> value(key, operation.getName(), values));
                case "getMap":
                    return proxy(RMap.class, (p, operation, values) -> map(key, operation.getName(), values));
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        });
    }

    private Object value(String key, String operation, Object[] values) {
        switch (operation) {
            case "get":
                return data.get(key);
            case "set":
            case "setAsync":
                data.put(key, values[0]);
                return null;
            case "setIfExistsAsync":
                data.computeIfPresent(key, (k, v) -> values[0]);
                return null;
            case "deleteAsync":
                data.remove(key);
                return null;
            default:
                throw new UnsupportedOperationException(operation);
        }
    }

    @SuppressWarnings("unchecked")
    private Object map(String key, String operation, Object[] values) {
        Map<Object, Object> map = (Map<Object, Object>) data.getOrDefault(key, new HashMap<>());

        switch (operation) {
            case "readAllMap":
                return new HashMap<>(map);
            case "putAll":
                map.putAll((Map<Object, Object>) values[0]);
                // As in Redis, an empty map does not exist
                if (!map.isEmpty()) data.put(key, map);
                return null;
            default:
                throw new UnsupportedOperationException(operation);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(FakeRedisson.class.getClassLoader(), new Class<?>[] {type}, handler);
    }
}
