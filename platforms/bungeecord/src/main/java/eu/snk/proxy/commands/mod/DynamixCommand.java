/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.commands.mod;

import de.dytanic.cloudnet.driver.CloudNetDriver;
import de.dytanic.cloudnet.driver.service.ServiceInfoSnapshot;
import eu.snk.api.lang.Lang;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

/** {@code /dynamix}: disconnects every player ({@code kickall}) or stops every server of a node ({@code del <node>}). */
public class DynamixCommand extends Command {
    /** Create the command. */
    public DynamixCommand() {
        super("dynamix", "admin.dynamix");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        if (!commandSender.hasPermission("admin.dynamix")) {
            return;
        }

        if (strings.length > 0) {
            switch (strings[0]) {
                case "kickall":
                    final TextComponent textComponent = new TextComponent(Lang.get("nodes.server-closed"));
                    textComponent.setColor(ChatColor.RED);
                    for (ProxiedPlayer player : ProxyServer.getInstance().getPlayers()) {
                        player.disconnect(textComponent);
                    }
                    break;
                case "del":
                    if (strings.length == 2) {
                        String nodeId = strings[1];

                        commandSender.sendMessage(Lang.get("nodes.shutting-down-node", "node", nodeId));

                        for (ServiceInfoSnapshot cloudService : CloudNetDriver.getInstance().getCloudServiceProvider().getCloudServices()) {
                            if (cloudService.getServiceId().getNodeUniqueId().equals(nodeId)) {
                                commandSender.sendMessage(Lang.get(
                                        "nodes.shutting-down-server", "server", cloudService.getServiceId().getName(), "node", nodeId));

                                cloudService.provider().stopAsync().onComplete(unused -> {
                                    commandSender.sendMessage(
                                            Lang.get("nodes.server-down", "server", cloudService.getServiceId().getName(), "node", nodeId));
                                });
                            }
                        }
                    }

                    break;
            }
        }
    }
}
