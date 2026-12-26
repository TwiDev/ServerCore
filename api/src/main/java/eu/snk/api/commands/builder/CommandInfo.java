/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.commands.builder;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Description of a {@link CommandBuilder}. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface CommandInfo {
    /** {@return the name of the command, without slash} */
    String name() default "";

    /** {@return what the command does} */
    String description() default "";

    /** {@return if the console cannot use the command} */
    boolean onlyPlayer() default true;

    /** {@return the other names of the command} */
    String[] aliases() default {};

    /** {@return the key of the message sent when the rank is not high enough, see {@link eu.snk.api.lang.Lang}} */
    String noPermissionMessage() default "command.no-permission";

    /** {@return the names of the required arguments, displayed when some are missing} */
    String[] args() default {};

    /** {@return the power needed to use the command, 0 for everyone. See {@link eu.snk.api.rank.RankList}} */
    int permission() default 0;

    /** {@return the time to wait between two uses, in seconds} */
    long cooldown() default 5;
}
