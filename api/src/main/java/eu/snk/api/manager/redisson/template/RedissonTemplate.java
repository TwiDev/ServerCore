/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.redisson.template;

import com.google.gson.Gson;
import eu.snk.api.SnkAPI;
import eu.snk.api.data.utils.DataType;
import eu.snk.api.drivers.Drivers;
import eu.snk.api.drivers.redisson.RedissonConnection;
import eu.snk.api.drivers.sql.SQLConnection;
import eu.snk.api.manager.sql.SQLManager;
import eu.snk.api.manager.sql.templates.SQLTemplate;
import eu.snk.api.manager.sql.templates.SQLValue;
import eu.snk.api.utils.JsonMap;
import lombok.Getter;
import org.redisson.api.RList;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data of one object (player, server, squad...) kept in Redis while it is used, so every server of the network sees the same values.
 *
 * <p>The keys are the constants of an enum annotated with {@link RedisKey}. A key and an SQL column with the same name contain the
 * same data. The life cycle is:
 * <ol>
 *   <li><b>load</b>: the rows are read from MySQL and copied into Redis with {@link #setupModel(SQLTemplate...)};</li>
 *   <li><b>use</b>: every server reads and writes in Redis only, which is much faster;</li>
 *   <li><b>save</b>: {@link #clearCache()} writes the values back to MySQL and removes them from Redis.</li>
 * </ol>
 *
 * <p>A server which did not load the data itself uses {@link #setupCache(Class[])}: the rows are only read again when saving.
 *
 * @param <E> enum of the keys
 */
public class RedissonTemplate<E> {
    private static final Logger LOGGER = Logger.getLogger(RedissonTemplate.class.getSimpleName());

    private static final Gson GSON = new Gson();

    private static final String PATH_SEPARATOR = "/";

    /** Main connection, used to write. */
    @Getter private final RedissonClient connection;

    /** Connection used to read: the replica if there is one, the main connection otherwise. */
    @Getter private final RedissonClient availableConnection;

    /** Enum of the keys. */
    @Getter private final Class<E> redisKey;

    /** Beginning of every key, for example {@code player/{uuid}/}. */
    @Getter private final String path;

    /** Identifier of the object: unique id of the player, id of the server... */
    @Getter private final Object primaryValue;

    /** Rows loaded by this server, to save. */
    private List<SQLTemplate> loadedTemplates = Collections.emptyList();

    /** Tables to save when the rows were loaded by another server. */
    private final List<Class<? extends SQLTemplate>> cachedTemplates = new ArrayList<>();

    /**
     * Use the main connection to read and write.
     *
     * @param redisKey enum of the keys
     * @param primaryValue identifier of the object
     */
    public RedissonTemplate(Class<E> redisKey, Object primaryValue) {
        this(redisKey, primaryValue, SnkAPI.get().getRedissonDriver(), null);
    }

    /**
     * Use the main connection to write, and a copy to read.
     *
     * @param redisKey enum of the keys
     * @param primaryValue identifier of the object
     * @param connection main connection
     * @param replica read-only copy of the main server, or null
     * @throws IllegalArgumentException if the class is not an enum annotated with {@link RedisKey}
     */
    public RedissonTemplate(
            Class<E> redisKey, Object primaryValue, Drivers<RedissonConnection> connection, Drivers<RedissonConnection> replica) {
        RedisKey key = redisKey.getAnnotation(RedisKey.class);
        if (key == null || !redisKey.isEnum()) {
            throw new IllegalArgumentException(redisKey.getName() + " must be an enum annotated with @RedisKey");
        }

        this.redisKey = redisKey;
        this.primaryValue = primaryValue;
        this.connection = connection.get().getRedissonClient();
        this.availableConnection = replica != null ? replica.get().getRedissonClient() : this.connection;

        String name = key.name().isEmpty() ? "" : key.name() + PATH_SEPARATOR;
        this.path = key.type().getPath() + name + primaryValue + PATH_SEPARATOR;
    }

    /**
     * Copy rows into Redis, and remember them to save them later.
     *
     * @param sqlTemplates rows read from the database
     * @return this object
     */
    public RedissonTemplate<E> setupModel(SQLTemplate... sqlTemplates) {
        this.loadedTemplates = Arrays.asList(sqlTemplates);
        this.loadedTemplates.forEach(this::load);

        return this;
    }

    /**
     * Use data which is already in Redis.
     *
     * @param templateClasses tables where the data must be saved
     * @return this object
     */
    @SafeVarargs
    public final RedissonTemplate<E> setupCache(Class<? extends SQLTemplate>... templateClasses) {
        this.cachedTemplates.addAll(Arrays.asList(templateClasses));

        return this;
    }

    /**
     * Full key of a constant, for example {@code player/{uuid}/member_name}.
     */
    private String key(E constant) {
        return path + columnName(constant);
    }

    private static String columnName(Object constant) {
        return constant.toString().toLowerCase();
    }

    /**
     * Copy the values of a row into Redis.
     */
    private void load(SQLTemplate template) {
        for (E constant : redisKey.getEnumConstants()) {
            SQLTemplate.SQLField field = template.getFields().get(columnName(constant));
            if (field == null) continue;

            Object value = SQLValue.unwrap(field.getValue());

            if (field.getColumn().isMap()) {
                connection.getMap(key(constant)).putAll(GSON.fromJson(value.toString(), JsonMap.class).getHashMap());
            } else if (value instanceof Long) {
                connection.getAtomicLong(key(constant)).set((long) value);
            } else {
                connection.getBucket(key(constant)).set(value);
            }
        }
    }

    /**
     * {@return the value, or null if it is not loaded}
     *
     * @param key key to read
     */
    public Object get(E key) {
        return availableConnection.getBucket(key(key)).get();
    }

    /**
     * {@return the value as text}
     *
     * @param key key to read
     * @throws NullPointerException if the value is not loaded
     */
    public String getString(E key) {
        return this.get(key).toString();
    }

    /**
     * {@return the value as a number, 0 if it is not loaded}
     *
     * @param key key to read
     */
    public long getLong(E key) {
        return availableConnection.getAtomicLong(key(key)).get();
    }

    /**
     * {@return the value as a boolean}
     *
     * @param key key to read
     * @throws NullPointerException if the value is not loaded
     */
    public boolean getBoolean(E key) {
        return Boolean.parseBoolean(getString(key));
    }

    /**
     * Change a value without waiting for Redis. Nothing happens if the value is not loaded: a player who has just left must not be
     * created again.
     *
     * @param key key to change
     * @param value new value
     */
    public void set(E key, Object value) {
        connection.getBucket(key(key)).setIfExistsAsync(value);
    }

    /**
     * Same as {@link #set(Object, Object)} for a text.
     *
     * @param key key to change
     * @param value new value
     */
    public void setString(E key, String value) {
        this.set(key, value);
    }

    /**
     * Change a number without waiting for Redis. The key is created if needed.
     *
     * @param key key to change
     * @param value new value
     */
    public void setLong(E key, long value) {
        connection.getAtomicLong(key(key)).setAsync(value);
    }

    /**
     * Same as {@link #set(Object, Object)} for a boolean, stored as text.
     *
     * @param key key to change
     * @param value new value
     */
    public void setBoolean(E key, boolean value) {
        this.setString(key, Boolean.toString(value));
    }

    /**
     * {@return the list, to read only}
     *
     * @param key key of the list
     * @param <V> type of the elements
     */
    public <V> RList<V> getList(E key) {
        return availableConnection.getList(key(key));
    }

    /**
     * {@return the map, to read only}
     *
     * @param key key of the map
     * @param <K> type of the keys
     * @param <V> type of the values
     */
    public <K, V> RMap<K, V> getHashMap(E key) {
        return availableConnection.getMap(key(key));
    }

    /**
     * {@return the map, whose changes are written in Redis}
     *
     * @param key key of the map
     * @param <K> type of the keys
     * @param <V> type of the values
     */
    public <K, V> RMap<K, V> getWritableHashMap(E key) {
        return connection.getMap(key(key));
    }

    /**
     * Save the data into the database, then remove it from Redis.
     */
    public void clearCache() {
        clearCache(SnkAPI.get().getSQLDriver());
    }

    /**
     * Save the data into a given database, then remove it from Redis.
     *
     * @param driver connection to the database
     */
    public void clearCache(Drivers<SQLConnection> driver) {
        this.saveData(driver);
        this.removeCache();
    }

    /**
     * Remove the data from Redis without saving it.
     */
    public void removeCache() {
        for (E constant : redisKey.getEnumConstants()) {
            connection.getBucket(key(constant)).deleteAsync();
        }
    }

    /**
     * Save the data into the database and keep it in Redis.
     *
     * @param driver connection to the database
     */
    public void saveData(Drivers<SQLConnection> driver) {
        if (!loadedTemplates.isEmpty()) {
            loadedTemplates.forEach(this::save);
            return;
        }

        cachedTemplates.forEach(templateClass -> new SQLManager<>(driver, templateClass).find(primaryValue).ifPresent(this::save));
    }

    /**
     * Copy the values of Redis into a row, with a single request.
     */
    private void save(SQLTemplate template) {
        Map<String, Object> values = new LinkedHashMap<>();
        boolean loaded = false;

        for (E constant : redisKey.getEnumConstants()) {
            SQLTemplate.SQLField field = template.getFields().get(columnName(constant));
            if (field == null) continue;

            if (field.getColumn().isMap()) {
                values.put(columnName(constant), GSON.toJson(new JsonMap<>(getHashMap(constant).readAllMap())));
                continue;
            }

            Object value = get(constant);
            if (value == null) continue;

            // Never overwrite a saved value because its key is missing
            values.put(columnName(constant), value);
            loaded = true;
        }

        // An empty map and a missing map are the same in Redis: do not erase the saved maps if nothing is loaded
        if (!loaded) return;

        try {
            template.setAll(values);
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Unable to save " + path + " into " + template.getTable(), e);
        }
    }

    /**
     * Declares that an enum contains the keys of a {@link RedissonTemplate}.
     */
    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface RedisKey {
        /** {@return an additional name in the path, empty by default} */
        String name() default "";

        /** {@return the kind of object, which is the beginning of the path} */
        DataType type() default DataType.OTHER;
    }
}
