/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.nameable.utils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates random nicknames which look like real player names.
 * The names only contain letters, digits and underscores, and are between 3 and 16 characters long.
 */
public final class NameGenerator {
    private static final int MAX_LENGTH = 16;

    private static final List<String> SYLLABLE_STARTS =
            List.of("b", "c", "d", "f", "g", "k", "l", "m", "n", "p", "r", "s", "t", "v", "z", "ch", "dr", "kr", "th", "tr");

    private static final List<String> SYLLABLE_ENDS = List.of("a", "e", "i", "o", "u", "y", "an", "el", "en", "is", "or", "ax");

    /** Decorations added around the name: %s is the name. */
    private static final List<String> DECORATIONS = List.of("xX%sXx", "%s_", "_%s_", "%sHD", "%sYT", "%sTV", "%sOff");

    /** Letters which can be replaced by a similar digit. */
    private static final Map<Character, Character> SIMILAR_DIGITS = Map.of('a', '4', 'e', '3', 'i', '1', 'o', '0');

    private NameGenerator() {}

    /** {@return a new random name, which may already be used by a player} */
    public static String generateName() {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        StringBuilder syllables = new StringBuilder();
        int syllableCount = random.nextInt(2, 4);
        for (int i = 0; i < syllableCount; i++) {
            syllables.append(pick(SYLLABLE_STARTS)).append(pick(SYLLABLE_ENDS));
        }

        String name = syllables.toString();
        if (random.nextBoolean()) name = Character.toUpperCase(name.charAt(0)) + name.substring(1);

        switch (random.nextInt(4)) {
            case 0:
                name += random.nextInt(1, 1000);
                break;
            case 1:
                name = replaceLetter(name);
                break;
            case 2:
                name = String.format(pick(DECORATIONS), name);
                break;
            default:
                // Keep the name without decoration
                break;
        }

        return name.length() > MAX_LENGTH ? name.substring(0, MAX_LENGTH) : name;
    }

    /**
     * Replace every occurrence of one letter by the digit which looks like it, if the name contains such a letter.
     */
    private static String replaceLetter(String name) {
        for (char letter : name.toCharArray()) {
            Character digit = SIMILAR_DIGITS.get(letter);
            if (digit != null) return name.replace(letter, digit);
        }

        return name;
    }

    private static String pick(List<String> values) {
        return values.get(ThreadLocalRandom.current().nextInt(values.size()));
    }
}
