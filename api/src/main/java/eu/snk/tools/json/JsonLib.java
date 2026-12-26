/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.tools.json;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import eu.snk.tools.ToolsFile;
import lombok.Getter;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Reads and writes JSON files. The fields annotated with {@link ExcludeJson} are ignored. */
public class JsonLib {
    private static final Logger LOGGER = Logger.getLogger(JsonLib.class.getSimpleName());

    /** Parser of the JSON texts. */
    @Getter private final JSONParser parser;

    private static final ExclusionStrategy exclusionStrategy = new ExclusionStrategy() {
        @Override
        public boolean shouldSkipField(FieldAttributes fieldAttributes) {
            return fieldAttributes.getAnnotations().stream().anyMatch(
                    annotation -> annotation.toString().contains(ExcludeJson.class.getName()));
        }

        @Override
        public boolean shouldSkipClass(Class<?> aClass) {
            return false;
        }
    };

    private static final Gson gson = new GsonBuilder()
                                             .addSerializationExclusionStrategy(exclusionStrategy)
                                             .addDeserializationExclusionStrategy(exclusionStrategy)
                                             .create();

    /**
     * Construct Json Lib.
     */
    public JsonLib() {
        this.parser = new JSONParser();
    }

    /**
     * Save Json Data into a file.
     *
     * @param c                 Data class
     * @param jsonFile          Json File instance
     * @param createIfNotExists create the file in not exist
     * @param <E>               Data type
     */
    public <E> void save(E c, ToolsFile jsonFile, boolean createIfNotExists) {
        this.write(gson.toJson(c), jsonFile.getFile(), createIfNotExists);
    }

    /**
     * Read json file a translate into a data class.
     *
     * @param translateClass data
     * @param file           ToolsFile instance
     * @param <E>            Data class type
     * @return data class
     */
    @SuppressWarnings("unchecked")
    public <E> E read(Class<E> translateClass, ToolsFile file) {
        try {
            return gson.fromJson(this.parse(file.getFile()).toJSONString(), translateClass);
        } catch (IOException | ParseException e) {
            LOGGER.log(Level.WARNING, "Unable to read " + file.getFile(), e);
        }

        try {
            return (E) translateClass.getConstructors()[0].newInstance();
        } catch (ReflectiveOperationException e) {
            LOGGER.log(Level.WARNING, "Unable to create a default " + translateClass.getSimpleName(), e);
        }

        return null;
    }

    /**
     * Read a file as a map.
     *
     * @param file file to read
     * @return the values of the file, by key
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> read(ToolsFile file) {
        try {
            return gson.fromJson(this.parse(file.getFile()).toJSONString(), Map.class);
        } catch (IOException | ParseException e) {
            LOGGER.log(Level.WARNING, "Unable to read " + file.getFile(), e);
        }

        return null;
    }

    /**
     * Write a map into a file.
     *
     * @param jsonFile file to write
     * @param values values to save
     * @param createIfNotExists true to create the file if it does not exist
     */
    public void save(ToolsFile jsonFile, HashMap<String, Object> values, boolean createIfNotExists) {
        this.write(gson.toJson(values), jsonFile.getFile(), createIfNotExists);
    }

    /**
     * Write a map into a file, which is created if needed.
     *
     * @param file file to write
     * @param values values to save
     */
    public void save(ToolsFile file, HashMap<String, Object> values) {
        this.save(file, values, true);
    }

    private JSONObject parse(File file) throws IOException, ParseException {
        try (FileReader reader = new FileReader(file)) {
            return (JSONObject) this.getParser().parse(reader);
        }
    }

    private void write(String json, File file, boolean createIfNotExists) {
        if (!file.exists() && !createIfNotExists) return;

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(json);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Unable to save " + file, e);
        }
    }
}
