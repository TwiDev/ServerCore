/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.tools;

import lombok.Getter;

import java.io.File;

/** File read or written by the tools. */
public class ToolsFile {
    /** File on the disk. */
    @Getter final File file;

    /**
     * Use a file.
     *
     * @param file file on the disk
     */
    public ToolsFile(File file) {
        this.file = file;
    }

    /**
     * Use a file.
     *
     * @param path path of the file
     */
    public ToolsFile(String path) {
        this.file = new File(path);
    }

    /**
     * For resource project files.
     *
     * @param path path of the file in resource dir
     * @param classLoader classloader
     */
    public ToolsFile(String path, ClassLoader classLoader) {
        this.file = new File(classLoader.getResource(path).getPath().replaceAll("%20", " "));
    }
}
