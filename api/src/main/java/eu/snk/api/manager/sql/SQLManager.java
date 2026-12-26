/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.sql;

import eu.snk.api.drivers.Drivers;
import eu.snk.api.drivers.sql.SQLConnection;
import eu.snk.api.manager.DriverManager;
import eu.snk.api.manager.sql.templates.SQLPlaceHolder;
import eu.snk.api.manager.sql.templates.SQLTemplate;
import eu.snk.api.manager.sql.templates.SQLTemplate.SQLField;
import eu.snk.api.manager.sql.templates.SQLTemplateMapping;
import eu.snk.api.manager.sql.templates.SQLValue;
import eu.snk.api.scheduler.Scheduler;
import lombok.Getter;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Reads and writes the rows of one table as Java objects.
 *
 * <p>The table is described by a {@link SQLTemplate}. Each method returns new objects, so a manager can be shared.
 *
 * <pre>{@code
 * SQLManager<WalletTemplate, UUID> wallets = new SQLManager<>(driver, WalletTemplate.class);
 *
 * WalletTemplate wallet = wallets.findOrCreate(player.getUUID());
 * wallet.set("member_solde", wallet.getSolde() + 100);
 * }</pre>
 *
 * @param <E> template of the table
 * @param <K> type of the primary key
 */
public class SQLManager<E extends SQLTemplate, K> extends DriverManager<SQLConnection> {
    private final Class<E> templateClass;

    /** Description of the table, never filled with a row. */
    private final E description;

    /** Default values of the columns which depend on the context, or null. */
    @Getter private final SQLPlaceHolder placeHolder;

    /**
     * Read and write a table.
     *
     * @param driver connection to the database
     * @param templateClass template of the table
     */
    public SQLManager(Drivers<SQLConnection> driver, Class<E> templateClass) {
        this(driver, templateClass, null);
    }

    /**
     * Read and write a table whose new rows depend on the context.
     *
     * @param driver connection to the database
     * @param templateClass template of the table
     * @param placeHolder values used to fill the new rows
     */
    public SQLManager(Drivers<SQLConnection> driver, Class<E> templateClass, SQLPlaceHolder placeHolder) {
        super(driver);

        this.templateClass = templateClass;
        this.placeHolder = placeHolder;
        this.description = newTemplate();
    }

    /**
     * Find a row by its primary key.
     *
     * @param key value of the primary key
     * @return the row, if it exists
     */
    public Optional<E> find(K key) {
        return findFirst(SQLStatements.where(description.getPrimaryKey()), key);
    }

    /**
     * Find the first row which matches a clause.
     *
     * @param clause end of the request, for example {@code WHERE member_name = ?}
     * @param parameters values of the clause, in order
     * @return the row, if there is one
     */
    public Optional<E> findFirst(String clause, Object... parameters) {
        List<E> rows = findAll(clause, parameters);

        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    /**
     * Read the whole table.
     *
     * @return every row
     */
    public List<E> findAll() {
        return findAll(null);
    }

    /**
     * Find every row which matches a clause.
     *
     * @param clause end of the request, for example {@code WHERE targetID = ? ORDER BY sanctionTS DESC}
     * @param parameters values of the clause, in order
     * @return the rows, empty if there is none
     */
    public List<E> findAll(String clause, Object... parameters) {
        return connection().queryList(SQLStatements.select(description.getTable(), clause), row -> {
            E template = newTemplate();
            template.populate(row);
            return template;
        }, Arrays.stream(parameters).map(SQLValue::unwrap).toArray());
    }

    /**
     * Same as {@link #findAll(String, Object...)}, on another thread.
     *
     * @param clause end of the request
     * @param parameters values of the clause, in order
     * @return the future rows
     */
    public CompletableFuture<List<E>> findAllAsync(String clause, Object... parameters) {
        return Scheduler.supply(() -> findAll(clause, parameters));
    }

    /**
     * Find a row by its primary key, or create it with the default values of the template.
     *
     * @param key value of the primary key
     * @return the existing or created row
     */
    public E findOrCreate(K key) {
        return find(key).orElseGet(() -> insert(key));
    }

    /**
     * Find a row by its {@linkplain SQLTemplate.SQLColumn#primaryColumn() primary column}, or create it. The value of the column comes
     * from the placeholders.
     *
     * @return the existing or created row
     * @throws IllegalStateException if the template has no primary column
     */
    public E findOrCreate() {
        E template = newTemplate();
        SQLField column = template.getPrimaryColumn();
        if (column == null) {
            throw new IllegalStateException(templateClass.getSimpleName() + " has no primary column");
        }

        return findFirst(SQLStatements.where(column.getColumn().columnName()), column.getDefaultValue()).orElseGet(this::insert);
    }

    /**
     * Create a row with the default values of the template. The primary key is generated by the database, unless it is also a column
     * of the template.
     *
     * @return the created row
     */
    public E insert() {
        return insert(null);
    }

    /**
     * Create a row with the default values of the template.
     *
     * @param key value of the primary key, or null to let the database generate it
     * @return the created row, read again from the database
     */
    @SuppressWarnings("unchecked")
    public E insert(K key) {
        E template = newTemplate();

        Map<String, Object> values = new LinkedHashMap<>();
        template.getFields().forEach((column, field) -> {
            if (!field.getColumn().generated()) values.put(column, SQLValue.unwrap(field.getDefaultValue()));
        });
        if (key != null) values.put(template.getPrimaryKey(), key);

        Optional<Object> generatedKey =
                connection().insert(SQLStatements.insert(template.getTable(), values.keySet()), values.values().toArray());

        Object insertedKey = values.get(template.getPrimaryKey());
        if (insertedKey == null) insertedKey = generatedKey.orElse(null);

        // The database may have filled other columns, such as the creation date
        return insertedKey != null ? find((K) insertedKey).orElse(template) : template;
    }

    /**
     * Delete a row.
     *
     * @param key value of the primary key
     * @return if a row was deleted
     */
    public boolean delete(K key) {
        return connection().update(SQLStatements.delete(description.getTable(), description.getPrimaryKey()), key) > 0;
    }

    private SQLConnection connection() {
        return getDriver().get();
    }

    /**
     * Create an empty template with the default values of its columns.
     */
    private E newTemplate() {
        E template = SQLTemplateMapping.of(templateClass).newInstance();
        template.setConnection(connection());
        template.setPlaceHolder(placeHolder);
        template.load();

        return template;
    }
}
