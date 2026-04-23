/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.j2eeKit.service;

import org.springframework.stereotype.Component;

/**
 * Spring-managed client for accessing the {@link CommandService}.
 *
 * <p>Replaces the legacy JNDI/EJB Home lookup with constructor injection.</p>
 *
 * @author Tim Fitzgerald
 */
@Component
public class CommandServiceClient {

    private final CommandService commandService;

    public CommandServiceClient(CommandService commandService) {
        this.commandService = commandService;
    }

    public CommandService getCommandService() {
        return commandService;
    }
}
