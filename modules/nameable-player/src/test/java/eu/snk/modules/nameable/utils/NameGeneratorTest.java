/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.nameable.utils;

import org.junit.jupiter.api.RepeatedTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

class NameGeneratorTest {
    @RepeatedTest(1000)
    void createsValidMinecraftNames() {
        String name = NameGenerator.generateName();

        assertTrue(name.matches("^\\w{3,16}$"), name);
    }
}
