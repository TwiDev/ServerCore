/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.redis;

import com.google.gson.Gson;
import eu.snk.api.SnkAPI;
import eu.snk.api.manager.redisson.template.RedissonTemplate;
import org.redisson.api.RedissonClient;

import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Shortcuts to the redis connections shared by every server of the network.
 */
public final class Redis {
    private static final Logger LOGGER = Logger.getLogger(Redis.class.getSimpleName());

    private static final Gson GSON = new Gson();

    private Redis() {}

    /**
     * Main connection, used to write data and publish messages.
     *
     * @return the main connection
     */
    public static RedissonClient client() {
        return SnkAPI.get().getRedissonDriver().get().getRedissonClient();
    }

    /**
     * Read-only connection: the replica if there is one, the main connection otherwise.
     *
     * @return the connection to use for the reads
     */
    public static RedissonClient reader() {
        return SnkAPI.get().getRedissonGetterDriver().get().getRedissonClient();
    }

    /**
     * Create a template using the main connection and the replica.
     *
     * @param <E> enum of the Redis keys
     * @param keys enum of the redis keys
     * @param primaryValue identifier of the player, server, squad...
     * @return the live data of this object
     */
    public static <E> RedissonTemplate<E> template(Class<E> keys, Object primaryValue) {
        return new RedissonTemplate<>(keys, primaryValue, SnkAPI.get().getRedissonDriver(), SnkAPI.get().getRedissonReplicaDriver());
    }

    /**
     * Receive the messages of a topic. An error in the listener is logged and does not stop the next messages.
     *
     * @param client connection which receives the messages: {@link #client()} or {@link #reader()}
     * @param topic name of the topic, see {@link RedisTopics}
     * @param listener called for each message
     */
    public static void subscribe(RedissonClient client, String topic, Consumer<String> listener) {
        client.getTopic(topic).addListener(String.class, (channel, message) -> {
            try {
                listener.accept(message);
            } catch (RuntimeException e) {
                LOGGER.log(Level.WARNING, "Unable to handle a message of the topic " + topic, e);
            }
        });
    }

    /**
     * Receive the messages of a topic as objects.
     *
     * @param client connection which receives the messages: {@link #client()} or {@link #reader()}
     * @param topic name of the topic, see {@link RedisTopics}
     * @param type class of the objects, sent with {@link #publishJson(String, Object)}
     * @param listener called for each object
     * @param <T> class of the objects
     */
    public static <T> void subscribeJson(RedissonClient client, String topic, Class<T> type, Consumer<T> listener) {
        subscribe(client, topic, message -> listener.accept(GSON.fromJson(message, type)));
    }

    /**
     * Send a message to every server which listens to a topic.
     *
     * @param topic name of the topic, see {@link RedisTopics}
     * @param message text to send
     */
    public static void publish(String topic, String message) {
        client().getTopic(topic).publish(message);
    }

    /**
     * Publish an object serialized to JSON.
     *
     * @param topic name of the topic, see {@link RedisTopics}
     * @param message object to send
     */
    public static void publishJson(String topic, Object message) {
        publish(topic, GSON.toJson(message));
    }
}
