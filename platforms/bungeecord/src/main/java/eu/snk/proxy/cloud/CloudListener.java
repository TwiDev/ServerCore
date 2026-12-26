/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.proxy.cloud;

import de.dytanic.cloudnet.driver.event.EventListener;
import de.dytanic.cloudnet.driver.event.events.service.CloudServiceStartEvent;
import de.dytanic.cloudnet.driver.event.events.service.CloudServiceStopEvent;
import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.messages.TextComponentBuilder;

/** Follows the servers started and stopped by CloudNet. */
public class CloudListener {
    /**
     * Tell the moderators that a server is starting.
     *
     * @param event started server
     */
    @EventListener
    public void onServiceStart(CloudServiceStartEvent event) {
        SnkAPI.get().getModeratorManager().sendToModerators(
                TextComponentBuilder.createTextComponent(Lang.get("network.server-starting", "server", event.getServiceInfo().getName())));
    }

    /**
     * Tell the moderators that a server is stopping, and remove it from the network.
     *
     * @param event stopped server
     */
    @EventListener
    public void onServiceStop(CloudServiceStopEvent event) {
        SnkAPI.get().getModeratorManager().sendToModerators(
                TextComponentBuilder.createTextComponent(Lang.get("network.server-stopping", "server", event.getServiceInfo().getName())));
    }
}
