/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.syncworld;

import java.util.ArrayList;
import java.util.List;

/** Worlds loaded by the servers of a template, saved in {@code world_loader.json}. */
public class TemplateWorldData {
    /** Names of the worlds. */
    public List<String> worldLoader = new ArrayList<>();

    /** {@return the names of the worlds, which can be modified} */
    public List<String> getWorldLoader() {
        return worldLoader;
    }
}
