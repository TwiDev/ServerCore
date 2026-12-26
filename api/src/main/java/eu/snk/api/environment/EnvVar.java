/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.environment;

import eu.snk.api.drivers.DriverType;
import lombok.Getter;

/**
 * Settings needed to connect to the data stores. The key in the file is the name in lower case with dashes, for example
 * {@code sql-host}.
 */
public enum EnvVar {
    /** Address of the MySQL server. */
    SQL_HOST(DriverType.MYSQL),
    /** Port of the MySQL server. */
    SQL_PORT(DriverType.MYSQL),
    /** Name of the database. */
    SQL_DATABASE(DriverType.MYSQL),
    /** MySQL user. */
    SQL_USERNAME(DriverType.MYSQL),
    /** Password of the MySQL user. */
    SQL_PASSWORD(DriverType.MYSQL),
    /** Address of the Redis server. */
    REDIS_HOST(DriverType.REDISSON),
    /** Port of the Redis server. */
    REDIS_PORT(DriverType.REDISSON),
    /** Password of the Redis server. Optional. */
    REDIS_PASSWORD(DriverType.REDISSON);

    /** Data store which uses this setting. */
    @Getter private final DriverType type;

    EnvVar(DriverType type) {
        this.type = type;
    }

    /** {@return the key of the setting in the {@code .properties} files} */
    @Override
    public String toString() {
        return super.toString().replace('_', '-').toLowerCase();
    }
}
