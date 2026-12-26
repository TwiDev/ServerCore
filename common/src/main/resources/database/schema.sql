-- Tables of the SNK France network (MySQL / MariaDB).
--
-- This schema was rebuilt from the templates of eu.snk.common.database.model: the names of the tables and columns are the real ones,
-- but the types, sizes and indexes may be different from the production database.

-- Accounts --------------------------------------------------------------------------------------------------------------------------

-- One row for each player.
CREATE TABLE IF NOT EXISTS members (
    member_uuid              VARCHAR(36)  NOT NULL PRIMARY KEY,
    member_name              VARCHAR(16)  NOT NULL,
    member_power             BIGINT       NOT NULL DEFAULT 0,
    member_power_reset       BIGINT       NOT NULL DEFAULT 0, -- end of the rank, 0 if it never expires
    member_scad              VARCHAR(64)  NOT NULL DEFAULT 'none',
    member_scad_closed       TEXT         NOT NULL, -- JSON
    member_profiles          TEXT         NOT NULL, -- JSON
    member_settings          TEXT         NOT NULL, -- JSON
    member_store_data        TEXT         NOT NULL, -- JSON
    member_nickname_activate BIGINT       NOT NULL DEFAULT 0
);

CREATE INDEX idx_members_name ON members (member_name);

-- Money of each player.
CREATE TABLE IF NOT EXISTS members_wallet (
    member_uuid  VARCHAR(36) NOT NULL PRIMARY KEY,
    member_solde BIGINT      NOT NULL DEFAULT 0,
    member_coins BIGINT      NOT NULL DEFAULT 100
);

-- Nickname of each player who can use one.
CREATE TABLE IF NOT EXISTS member_nameable (
    member_uuid             VARCHAR(36) NOT NULL PRIMARY KEY,
    member_nickname         VARCHAR(16) NOT NULL DEFAULT 'none',
    member_skin             TEXT        NOT NULL,
    member_power            BIGINT      NOT NULL DEFAULT 0,
    member_nickname_history TEXT        NOT NULL
);

-- Friends (relationship_type = 1) and friend requests (relationship_type = 0).
CREATE TABLE IF NOT EXISTS members_relationships (
    relationship_id   INT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    member_id_1       VARCHAR(36) NOT NULL,
    member_id_2       VARCHAR(36) NOT NULL,
    member_name_1     VARCHAR(16) NOT NULL,
    member_name_2     VARCHAR(16) NOT NULL,
    relationship_type INT         NOT NULL DEFAULT 0
);

CREATE INDEX idx_relationships_1 ON members_relationships (member_id_1);
CREATE INDEX idx_relationships_2 ON members_relationships (member_id_2);

-- Game profiles ---------------------------------------------------------------------------------------------------------------------
-- A player has several profiles. In these tables, member_uuid is the id of the profile.

CREATE TABLE IF NOT EXISTS members_data (
    member_uuid        VARCHAR(36) NOT NULL PRIMARY KEY,
    member_areas       TEXT        NOT NULL, -- JSON
    member_recipes     TEXT        NOT NULL, -- JSON
    member_quests_data TEXT        NOT NULL  -- JSON
);

CREATE TABLE IF NOT EXISTS members_job (
    member_uuid    VARCHAR(36) NOT NULL PRIMARY KEY,
    job_levels     TEXT        NOT NULL, -- JSON
    job_miner      BIGINT      NOT NULL DEFAULT 0,
    job_hunter     BIGINT      NOT NULL DEFAULT 0,
    job_fisher     BIGINT      NOT NULL DEFAULT 0,
    job_soldier    BIGINT      NOT NULL DEFAULT 0,
    job_farmer     BIGINT      NOT NULL DEFAULT 0,
    job_lumberjack BIGINT      NOT NULL DEFAULT 0,
    job_data       TEXT        NOT NULL  -- JSON
);

-- Squads ----------------------------------------------------------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS members_squad (
    squad_id                     BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    squad_name                   VARCHAR(64) NOT NULL UNIQUE,
    squad_data                   TEXT        NOT NULL, -- JSON
    squad_house                  TEXT        NOT NULL, -- JSON
    squad_perms                  TEXT        NOT NULL, -- JSON
    squad_solde                  BIGINT      NOT NULL DEFAULT 0,
    squad_parameters             TEXT        NOT NULL, -- JSON
    squad_level                  BIGINT      NOT NULL DEFAULT 1,
    squad_xp                     BIGINT      NOT NULL DEFAULT 0,
    squad_current_achievements   TEXT        NOT NULL, -- JSON
    squad_completed_achievements TEXT        NOT NULL, -- JSON
    squad_requests               TEXT        NOT NULL, -- JSON
    squad_description            TEXT        NOT NULL
);

-- Moderation ------------------------------------------------------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS moderator (
    moderator_uuid   VARCHAR(36) NOT NULL PRIMARY KEY,
    moderator_mod    VARCHAR(5)  NOT NULL DEFAULT 'false',
    moderator_vanish VARCHAR(5)  NOT NULL DEFAULT 'false',
    moderator_cible  VARCHAR(16) NOT NULL DEFAULT 'none'
);

CREATE TABLE IF NOT EXISTS moderators_logs (
    id     BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    author VARCHAR(36) NOT NULL,
    data   TEXT,
    reason TEXT,
    action VARCHAR(64) NOT NULL,
    time   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Bans, mutes, kicks and warnings.
CREATE TABLE IF NOT EXISTS sanction (
    sanctionID   INT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    targetID     VARCHAR(36) NOT NULL,
    authorID     VARCHAR(36) NOT NULL,
    sanctionType VARCHAR(16) NOT NULL,
    reason       TEXT        NOT NULL,
    sanctionTS   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    endTS        VARCHAR(20) NOT NULL, -- milliseconds, -1 if permanent, -2 without duration
    canceller    VARCHAR(36) NOT NULL DEFAULT 'none'
);

CREATE INDEX idx_sanction_target ON sanction (targetID);

-- Network ---------------------------------------------------------------------------------------------------------------------------

-- One row for each running server, deleted when it stops.
CREATE TABLE IF NOT EXISTS servers_list (
    server_id      BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    server_name    VARCHAR(64) NOT NULL UNIQUE,
    server_limit   BIGINT      NOT NULL,
    server_access  BIGINT      NOT NULL DEFAULT 0,
    server_type    VARCHAR(16) NOT NULL,
    server_status  VARCHAR(16) NOT NULL,
    server_address VARCHAR(45) NOT NULL,
    server_port    INT         NOT NULL
);
