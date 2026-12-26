/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.lang;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;

/**
 * Texts shown to the players.
 *
 * <p>No text is written in the code: it is read in the file {@code lang/fr.yml}, with a key such as {@code friends.request-sent}. The
 * variables of a text are written between braces:
 *
 * <pre>{@code
 * # lang/fr.yml
 * friends:
 *   request-sent: "&7Demande envoyée au joueur &a{player}"
 *
 * // Java
 * player.sendMessage(Lang.get("friends.request-sent", "player", target.getName()));
 * }</pre>
 *
 * <p>When a server starts, {@link #load(File, String)} copies the file into the folder of the plugin, where the administrators can edit
 * it. A text removed from this copy keeps its default value. The colors are written with {@code &}, and {@code {prefix}} always gives
 * the name of the network displayed before the messages.
 *
 * <p>Some texts are kept by enums, so the file must be loaded before any other class is used, and a change needs a restart.
 */
public final class Lang {
    /** Language of the texts which are always available. */
    public static final String DEFAULT_LANGUAGE = "fr";

    private static final Logger LOGGER = Logger.getLogger(Lang.class.getSimpleName());

    private static final Pattern COLOR = Pattern.compile("&([0-9a-fk-orA-FK-OR])");

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{([a-z-]+)}");

    private static final String PREFIX = "prefix";

    /** Key -> text, with its colors. The default texts are used until {@link #load(File, String)} is called. */
    private static volatile Map<String, String> texts = Collections.unmodifiableMap(readDefault(DEFAULT_LANGUAGE));

    private Lang() {}

    /**
     * Read the texts of a server. The file is created if it does not exist.
     *
     * @param pluginFolder folder of the plugin. The texts are in {@code lang/<language>.yml}
     * @param language name of the file, for example {@code fr}
     */
    public static synchronized void load(File pluginFolder, String language) {
        Map<String, String> loaded = readDefault(DEFAULT_LANGUAGE);
        if (!language.equals(DEFAULT_LANGUAGE)) loaded.putAll(readDefault(language));

        File file = new File(pluginFolder, resourceName(language));

        try {
            if (!file.exists()) copyDefault(language, file);

            if (file.exists()) {
                try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                    loaded.putAll(read(reader));
                }
            } else {
                LOGGER.warning("The language file " + file + " does not exist: the default texts are used");
            }
        } catch (IOException | YAMLException e) {
            LOGGER.log(Level.SEVERE, "Unable to read the language file " + file + ": the default texts are used", e);
        }

        texts = Collections.unmodifiableMap(loaded);
    }

    /**
     * Find a text.
     *
     * @param key key of the text, for example {@code friends.request-sent}
     * @param placeholders name of each variable, followed by its value
     * @return the text with its colors and variables, or the key if the text does not exist
     */
    public static String get(String key, Object... placeholders) {
        String text = texts.get(key);

        if (text == null) {
            LOGGER.warning("Missing text: " + key);
            return key;
        }

        if (text.indexOf('{') == -1) return text;

        // A single pass: a value which contains braces, such as a message of a player, is never read as a variable
        return PLACEHOLDER.matcher(text).replaceAll(match -> {
            String value = findValue(match.group(1), placeholders);
            return Matcher.quoteReplacement(value == null ? match.group() : value);
        });
    }

    /** {@return every text of this server, by key} */
    public static Map<String, String> getTexts() {
        return texts;
    }

    private static String findValue(String name, Object[] placeholders) {
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            if (name.equals(placeholders[i])) return String.valueOf(placeholders[i + 1]);
        }

        return name.equals(PREFIX) ? texts.get(PREFIX) : null;
    }

    private static String resourceName(String language) {
        return "lang/" + language + ".yml";
    }

    private static InputStream openDefault(String language) {
        return Lang.class.getClassLoader().getResourceAsStream(resourceName(language));
    }

    private static Map<String, String> readDefault(String language) {
        try (InputStream resource = openDefault(language)) {
            if (resource == null) return new LinkedHashMap<>();

            return read(new InputStreamReader(resource, StandardCharsets.UTF_8));
        } catch (IOException | YAMLException e) {
            LOGGER.log(Level.SEVERE, "Unable to read the default texts: " + language, e);
            return new LinkedHashMap<>();
        }
    }

    private static void copyDefault(String language, File file) throws IOException {
        try (InputStream resource = openDefault(language)) {
            if (resource == null) return;

            Files.createDirectories(file.getParentFile().toPath());
            Files.copy(resource, file.toPath());
        }
    }

    private static Map<String, String> read(Reader reader) {
        Map<String, String> result = new LinkedHashMap<>();
        Object content = new Yaml(new SafeConstructor(new LoaderOptions())).load(reader);

        if (content instanceof Map) flatten("", (Map<?, ?>) content, result);
        return result;
    }

    /** Give each text the full path of its key: the text "accept" of the section "friends" becomes "friends.accept". */
    private static void flatten(String section, Map<?, ?> content, Map<String, String> result) {
        content.forEach((name, value) -> {
            if (value instanceof Map) {
                flatten(section + name + '.', (Map<?, ?>) value, result);
            } else if (value != null) {
                result.put(section + name, COLOR.matcher(value.toString()).replaceAll("§$1"));
            }
        });
    }
}
