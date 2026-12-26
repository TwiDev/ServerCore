/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.syncworld;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WorldArchiveTest {
    @TempDir Path folder;

    @Test
    void restoresTheSameFiles() throws IOException {
        Files.createDirectories(folder.resolve("world/region"));
        Files.writeString(folder.resolve("world/level.dat"), "level");
        Files.writeString(folder.resolve("world/region/r.0.0.mca"), "region");

        WorldArchive.zip(folder.resolve("world").toFile(), folder.resolve("world.zip").toFile());
        WorldArchive.unzip(folder.resolve("world.zip").toFile(), folder.resolve("copy").toFile());

        assertEquals("level", Files.readString(folder.resolve("copy/level.dat")));
        assertEquals("region", Files.readString(folder.resolve("copy/region/r.0.0.mca")));
    }

    @Test
    void refusesToWriteOutsideOfTheFolder() throws IOException {
        Path archive = folder.resolve("evil.zip");
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(archive))) {
            zip.putNextEntry(new ZipEntry("../evil.txt"));
            zip.write(1);
        }

        assertThrows(IOException.class, () -> WorldArchive.unzip(archive.toFile(), folder.resolve("world").toFile()));
        assertFalse(Files.exists(folder.resolve("evil.txt")));
    }
}
