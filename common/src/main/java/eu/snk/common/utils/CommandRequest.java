/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.utils;

/**
 * Message asking the proxy to execute a command for a player.
 *
 * @param requester name of the player
 * @param args words typed after the command
 * @param command name of the command
 */
public record CommandRequest(String requester, String[] args, String command) {}
