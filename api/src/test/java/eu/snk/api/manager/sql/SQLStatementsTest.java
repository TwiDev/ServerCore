/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.manager.sql;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SQLStatementsTest {
    @Test
    void writesSelect() {
        assertEquals("SELECT * FROM `members`", SQLStatements.select("members", null));
        assertEquals(
                "SELECT * FROM `members` WHERE `member_name` = ?", SQLStatements.select("members", SQLStatements.where("member_name")));
    }

    @Test
    void writesOneParameterForEachValue() {
        assertEquals("INSERT INTO `members` (`member_name`, `member_power`) VALUES (?, ?)",
                SQLStatements.insert("members", List.of("member_name", "member_power")));
        assertEquals("UPDATE `members` SET `member_name` = ?, `member_power` = ? WHERE `member_uuid` = ?",
                SQLStatements.update("members", List.of("member_name", "member_power"), "member_uuid"));
        assertEquals("DELETE FROM `members` WHERE `member_uuid` = ?", SQLStatements.delete("members", "member_uuid"));
    }
}
