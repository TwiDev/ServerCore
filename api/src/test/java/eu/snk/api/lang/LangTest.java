/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.lang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks the language file and the way it is read. */
class LangTest {
    private static final Pattern USED_KEY = Pattern.compile("Lang\\s*\\.get\\(\\s*\"([^\"]+)\"");

    @TempDir Path folder;

    @AfterEach
    void restoreDefaultTexts() throws IOException {
        Files.deleteIfExists(this.file());
        Lang.load(folder.toFile(), "fr");
    }

    private Path file() {
        return folder.resolve("lang").resolve("fr.yml");
    }

    private void write(String content) throws IOException {
        Files.createDirectories(this.file().getParent());
        Files.writeString(this.file(), content);
    }

    @Test
    void replacesVariablesAndColors() {
        assertEquals("§8§l» §7Vous êtes désormais amis avec le joueur §aTwiDev", Lang.get("friends.accepted", "player", "TwiDev"));
    }

    @Test
    void addsThePrefixByItself() {
        assertTrue(Lang.get("infos.sanctions.none").startsWith(Lang.get("prefix")));
    }

    @Test
    void createsTheFileOfTheServer() {
        Lang.load(folder.toFile(), "fr");

        assertTrue(Files.exists(this.file()));
    }

    @Test
    void usesTheTextsOfTheServer() throws IOException {
        this.write("friends:\n  accepted: '&b{player} est ton ami'\n");
        Lang.load(folder.toFile(), "fr");

        assertEquals("§bTwiDev est ton ami", Lang.get("friends.accepted", "player", "TwiDev"));
        assertEquals("§a§lAmis", Lang.get("friends.title"), "a text missing from the file keeps its default value");
    }

    @Test
    void keepsTheDefaultTextsIfTheFileIsInvalid() throws IOException {
        this.write("friends: [");
        Lang.load(folder.toFile(), "fr");

        assertEquals("§a§lAmis", Lang.get("friends.title"));
    }

    @Test
    void neverReadsAVariableInAValue() {
        assertEquals(" §8§l» §7§f{color} $1 &a", Lang.get("chat.message", "color", "§f", "message", "{color} $1 &a"));
    }

    @Test
    void returnsTheKeyOfAMissingText() {
        assertEquals("unknown.key", Lang.get("unknown.key"));
    }

    @Test
    void theFileContainsEveryTextOfTheCodeAndNothingElse() throws IOException {
        File repository = new File("..");
        Assumptions.assumeTrue(new File(repository, "platforms").exists(), "the test does not run in the repository");

        Set<String> usedKeys = new TreeSet<>();
        try (Stream<Path> files = Files.walk(repository.toPath())) {
            for (Path path : files.filter(LangTest::isSource).collect(Collectors.toList())) {
                Matcher matcher = USED_KEY.matcher(Files.readString(path));
                while (matcher.find())
                    usedKeys.add(matcher.group(1));
            }
        }
        usedKeys.add("prefix");
        usedKeys.add("command.no-permission"); // Default value of CommandInfo

        assertEquals(usedKeys, new TreeSet<>(Lang.getTexts().keySet()));
    }

    private static boolean isSource(Path path) {
        String name = path.toString().replace('\\', '/');
        return name.contains("/src/main/java/") && name.endsWith(".java") && !name.endsWith("/Lang.java");
    }
}
