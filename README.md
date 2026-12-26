<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/logo-dark.png">
  <img src="docs/images/logo.png" alt="SNK France logo" width="300">
</picture>

# SNK Core

**The core of SNK France, a French Minecraft server network played by 50,000 people.**

![Java 17](https://img.shields.io/badge/Java-17-E76F00?style=flat-square&logo=openjdk&logoColor=white)
![Minecraft 1.17.1](https://img.shields.io/badge/Minecraft-1.17.1-62B47A?style=flat-square)
![Spigot and BungeeCord](https://img.shields.io/badge/Spigot-BungeeCord-F7CF0D?style=flat-square)
![Redis](https://img.shields.io/badge/Redis-Redisson-DC382D?style=flat-square&logo=redis&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-HikariCP-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-multi--module-C71A36?style=flat-square&logo=apachemaven&logoColor=white)
![Status: archived](https://img.shields.io/badge/status-archived-6E7681?style=flat-square)

[Introduction](#introduction) ·
[Architecture](#architecture) ·
[Features](#features) ·
[How it works](#how-it-works) ·
[Code tour](#code-tour) ·
[Build](#build-and-configuration)

</div>

> [!NOTE]
> SNK France is closed. This repository is a public archive of its code, published as a portfolio. It depends on private services, so it is meant to be read, not installed as is.

## Introduction

### What is a Minecraft server?

Minecraft can be played alone, or online on servers run by the community. The official game only offers a simple shared world. Everything else, such as accounts, ranks, menus, a store, moderation or new game modes, is added by **plugins**: Java programs loaded by the server, which react to what the players do.

A single server cannot hold hundreds of players in good conditions. Large communities therefore run a **network**: many servers which look like one. Players connect to a **proxy**, which sends them from one server to another without disconnecting them.

This is where it becomes a distributed system. When a player changes server, his money, friends, inventory and sanctions must follow him at once. When a server crashes, nothing should be lost.

### What was SNK France?

SNK France was a French-speaking Minecraft network inspired by *Attack on Titan* (*Shingeki no Kyojin*, hence the name). Players joined an army corps, progressed as a soldier and in their jobs, and formed squads together. A large community grew around it, on Discord and YouTube.

<table align="center">
  <tr>
    <td align="center" width="180"><h3>50,000</h3>unique players</td>
    <td align="center" width="180"><h3>400+</h3>players online at launch</td>
    <td align="center" width="180"><h3>10,000</h3>members on Discord</td>
    <td align="center" width="180"><h3>8,000+</h3>private commits</td>
  </tr>
</table>

### My role

I am **TwiDev**. I worked on SNK France from 2021 to 2025, as an administrator and the lead developer.

The launch put the infrastructure under real pressure, with more than 400 players online at the same time. The architecture below is made for these moments: queues shared by the proxies, live data in memory, and game servers which start on demand.

### Timeline

| Year | What happened |
| --- | --- |
| **2021** | First version of the core |
| **2022 to 2024** | Second version, written anew. Most of this repository dates from this period |
| **2025** | My last year on the project |
| **2026** | Cleanup, documentation and tests, to publish the archives |

### What is in this repository?

**SNK Core** is the layer shared by every server of the network: every other plugin starts from this code. The gameplay itself is in other plugins, which are not published here.

| Folder | Purpose |
| --- | --- |
| [**api**](api) | What a plugin can do on the network: find a player, send him a message anywhere, open a menu, save data. The other plugins only depend on it |
| [**common**](common) | How it is done: the implementation of the API, shared by the proxies and the game servers |
| [**platforms**](platforms) | The two main plugins: one for the proxies, one for the game servers |
| [**modules**](modules) | Optional plugins: nicknames, and deployment of the worlds |

## Architecture

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/architecture-dark.svg">
  <img src="docs/images/architecture.svg" alt="Players connect to BungeeCord proxies, which send them to Spigot game servers. Every server shares its live data in Redis and its durable data in MySQL. CloudNet starts the servers, and the online store and the web API are connected to the network.">
</picture>

| Component | Why it is here |
| --- | --- |
| **BungeeCord** | Single entry point. Keeps the connection of the player while he changes server |
| **Spigot** | Runs the worlds. Every game server loads the same plugin and declares its kind in its configuration |
| **Redis** | Memory of the network. Every server reads the same players, and talks to the others through channels. An optional local replica makes the reads faster |
| **MySQL** | Keeps the accounts, purchases, squads and sanctions |
| **CloudNet 3** | Creates servers from templates when they are needed |

### Modules

```mermaid
flowchart BT
    api["<b>api</b><br/>contracts, data access,<br/>menus, messages, texts"]
    common["<b>common</b><br/>players, servers, squads,<br/>friends, sanctions"]
    bungee["<b>platforms/bungeecord</b><br/>proxy plugin"]
    spigot["<b>platforms/spigot</b><br/>game server plugin"]
    nick["<b>modules/nameable-player</b><br/>nicknames"]
    sync["<b>modules/synchronous-world</b><br/>deployment of the worlds"]
    game["Gameplay plugins<br/><i>not published</i>"]

    common --> api
    bungee --> common
    spigot --> common
    nick --> api
    sync --> api
    game -.-> api

    style game stroke-dasharray: 5 5
```

## Features

**For the players**

- **Game profiles**: several independent saves for one account, to rename, delete or recover
- **Friends**: requests, notifications and teleportation, whatever the server of each friend
- **Squads**: clans with ranks, permissions, a bank, upgrades and a private chat
- **Store**: ranks, boosters, chests and cosmetics, with a history of the purchases
- **Bedrock support**: the menus can be shown as native forms on phones and consoles
- **Nicknames**: play under another name, rank and skin

**For the staff**

- **Moderation mode**: invisible, with a set of tools and the inventory saved in the meantime
- **Sanctions**: bans, mutes, kicks and warnings applied on the whole network at once, with their history
- **Control of the network**: start a server, change its slots, close it for maintenance, without any restart
- **World deployment**: save a map from the game, then send it to the server templates

**For the developers**

- **One API** for every plugin, whatever the platform
- **Small ORM** for MySQL, and templates which keep the same objects alive in Redis
- **Menus, commands and messages** described in a few lines
- **One language file** for every text, see [Texts](#texts)

## How it works

### The journey of a player

```mermaid
sequenceDiagram
    autonumber
    actor P as Player
    participant B as Proxy
    participant R as Redis
    participant M as MySQL
    participant L as Lobby
    participant W as Game world

    P->>B: Connects
    B->>M: Reads his account and sanctions
    M-->>B: Rows
    B->>R: Copies his live data
    B->>L: After the login, sends him to the lobby with the fewest players
    P->>B: Asks to play
    alt The world is full
        B->>R: Adds him to the shared queue
        R-->>B: His turn has come
    end
    B->>W: Sends him to the world
    W->>R: Reads his live data
    W->>P: Shows his game profiles and the resource pack
    Note over W,R: While he plays, every change goes to Redis
    P->>B: Leaves
    W->>R: Publishes "his inventory is saved"
    R-->>B: Message received
    B->>M: Saves the live data
    B->>R: Clears it
```

### Talking between servers

Two players are rarely on the same server. The plugins never need to know where someone is: they publish a message in Redis, and the right server handles it.

```mermaid
sequenceDiagram
    participant A as World 1<br/>(Alice)
    participant R as Redis
    participant B as World 2<br/>(Bob)
    participant C as Other servers

    A->>R: /f add Bob → publish(networkMessages)
    par Every server receives the message
        R-->>B: message
        R-->>C: message
    end
    B->>B: Bob is here: shows it with "Accept" and "Refuse"
    C->>C: Bob is not here: ignored
```

Each channel is listed and explained in [`RedisTopics`](common/src/main/java/eu/snk/common/redis/RedisTopics.java).

### Data access

```mermaid
flowchart LR
    code["Commands, menus,<br/>listeners"]
    subgraph durable["Durable data"]
        direction LR
        db["Database"] --> repo["Repositories<br/><i>players, sanctions, squads,<br/>relationships, servers</i>"] --> manager["SQLManager"] --> connection["SQLConnection"]
    end
    subgraph live["Live data"]
        template["RedissonTemplate"]
    end
    mysql[("MySQL")]
    redis[("Redis")]

    code --> db
    code --> template
    connection --> mysql
    template --> redis
    template <-->|"loaded when a player joins,<br/>saved when he leaves"| mysql
```

A table is a class. Requests are always prepared, and all the SQL of the project is in five repositories.

```java
@Getter
public class WalletTemplate extends SQLTemplate {
    @SQLColumn(columnName = "member_solde")
    private long solde = 0;

    @SQLColumn(columnName = "member_coins")
    private long coins = 100;

    public WalletTemplate() {
        super("member_uuid", "members_wallet");
    }
}
```

```java
SQLManager<WalletTemplate, UUID> wallets = new SQLManager<>(driver, WalletTemplate.class);

WalletTemplate wallet = wallets.findOrCreate(player.getUUID());
wallet.set("member_solde", wallet.getSolde() + 100);
```

<details>
<summary><b>Database schema</b></summary>

<br/>

```mermaid
erDiagram
    members ||--o| members_wallet : "has money"
    members ||--o| member_nameable : "may use a nickname"
    members ||--o{ members_data : "has game profiles"
    members_data ||--|| members_job : "has jobs"
    members }o--o| members_squad : "belongs to"
    members ||--o{ members_relationships : "has friends"
    members ||--o{ sanction : "receives"
    members ||--o| moderator : "may be"
    moderator ||--o{ sanction : "gives"
    moderator ||--o{ moderators_logs : "writes"

    members {
        uuid member_uuid PK
        string member_name
        long member_power "rank"
        json member_settings
        json member_store_data "purchases"
    }
    members_data {
        uuid member_uuid PK "id of the profile"
        json member_areas
        json member_quests_data
    }
    members_squad {
        long squad_id PK
        string squad_name
        json squad_data "members and ranks"
        long squad_solde "bank"
    }
    sanction {
        int sanctionID PK
        uuid targetID
        uuid authorID
        string sanctionType
        string endTS
    }
    members_relationships {
        int relationship_id PK
        uuid member_id_1
        uuid member_id_2
        int relationship_type
    }
```

The tables are created by [`schema.sql`](common/src/main/resources/database/schema.sql). It was rebuilt from the code, so some types may differ from the original database.

</details>

### Texts

The texts shown to the players are not written in the code. They are all in one file, [`lang/fr.yml`](api/src/main/resources/lang/fr.yml), copied into the folder of the plugin when a server starts for the first time.

```yaml
# Spigot: /friends
friends:
  accepted: "&8&l» &7Vous êtes désormais amis avec le joueur &a{player}"
```

```java
player.sendMessage(Lang.get("friends.accepted", "player", target.getName()));
```

To translate the network, copy the file as `lang/en.yml`, for example, and set `SNK_LANG=en`. A missing text keeps its French version.

## Code tour

About 300 classes, all documented. These are good places to start:

| Class | What you will see |
| --- | --- |
| [`SnkAPI`](api/src/main/java/eu/snk/api/SnkAPI.java) | Entry point of every plugin |
| [`SQLManager`](api/src/main/java/eu/snk/api/manager/sql/SQLManager.java) | Reads and writes objects in MySQL |
| [`RedissonTemplate`](api/src/main/java/eu/snk/api/manager/redisson/template/RedissonTemplate.java) | Life of an object between MySQL and Redis |
| [`CustomGUI`](api/src/main/java/eu/snk/api/ui/CustomGUI.java) | Clickable menus, for Java and Bedrock players |
| [`NetworkPlayer`](common/src/main/java/eu/snk/common/players/NetworkPlayer.java) | A player shared by every server |
| [`LoginListener`](platforms/bungeecord/src/main/java/eu/snk/proxy/listeners/LoginListener.java) | Checks made when a player connects or changes server |
| [`LimboServer`](platforms/bungeecord/src/main/java/eu/snk/proxy/limbo/LimboServer.java) | Queues shared by the proxies |
| [`StoreOffer`](platforms/spigot/src/main/java/eu/snk/spigot/store/StoreOffer.java) | Offers of the store, from the click to the delivery |

```
snk-core
├── api                             Contracts and shared tools
│   ├── eu.snk.api                  Players, servers, squads, sanctions, menus, data access, texts
│   └── eu.snk.tools                Scoreboard, notifications, JSON, YAML
├── common                          Implementation of the API
├── platforms
│   ├── bungeecord                  Plugin of the proxies
│   └── spigot                      Plugin of the game servers
├── modules
│   ├── nameable-player             Nicknames (/nick)
│   └── synchronous-world           Deployment of the worlds (/syncworld)
├── docs                            Images of this page
└── Jenkinsfile                     Build, tests and deployment
```

## Build and configuration

<details>
<summary><b>Requirements and build</b></summary>

<br/>

```bash
mvn clean package
```

Java 17 and Maven are needed, with three dependencies which are not on the public repositories:

- **Spigot 1.17.1**, installed with [BuildTools](https://www.spigotmc.org/wiki/buildtools/), with the option `--remapped` for `synchronous-world`
- **BungeeCord**: put `BungeeCord.jar` in `platforms/bungeecord/libs/`
- **swiftlogin-api**, the authentication plugin of the network, which is private. Set the address of the repository with `-Dprivate.repository.url=...`, and see [`settings.example.xml`](settings.example.xml) for the credentials

The unit tests run with `mvn test`. They use an in-memory H2 database, so no server is needed.

</details>

<details>
<summary><b>Configuration of a server</b></summary>

<br/>

The credentials of the databases are read in `sql.properties`, `jsql.properties`, `redis.properties` and, for the local replica, `redis_replica.properties`.

| Environment variable | Purpose | Default |
| --- | --- | --- |
| `SNK_DATA_FOLDER` | Folder of the credentials | `/home/data/` |
| `SNK_LANG` | Language of the texts | `fr` |
| `SNK_API_URL` | Address of the web API | `http://localhost:3015` |
| `SNK_API_KEY` | Key of the web API, for `/syncworld` | empty |
| `SNK_RESOURCE_PACK_URL` | Address of the resource pack | `$SNK_API_URL/texture` |
| `SNK_STORE_KEY` | Key of the online store | none: deliveries disabled |
| `SNK_NODE_ADDRESS` | Address of the main node | `127.0.0.1` |
| `SNK_TEMPLATES_FOLDER` | Folder of the CloudNet templates | `local/templates` |

Each game server declares itself in its `server.properties` with `server-name`, `server-type` and `slots`.

</details>

## Credits and license

SNK France was a team project. Thank you to the developers, builders, artists, moderators and players who made it live for all these years.

The code is published to be read: **all rights reserved**, see the header of the files. Some files come from other open source projects and keep their own license, see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

SNK France was a fan project. It is not affiliated with Mojang, Microsoft, or the authors and publishers of *Attack on Titan*.
