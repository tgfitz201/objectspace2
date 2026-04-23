/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.service;

/**
 * CommandService - The service interface for executing commands.
 *
 * <ul>
 *   <li>ping - Service health check</li>
 *   <li>execute - Run a command</li>
 *   <li>executeInReadTxn - Run a command in a read-only transaction</li>
 *   <li>executeInWriteTxn - Run a command in a write transaction</li>
 * </ul>
 *
 * @author Tim Fitzgerald
 */
public interface CommandService {

    boolean ping();

    Command<?, ?> execute(Command<?, ?> c);

    Command<?, ?> executeInReadTxn(Command<?, ?> c);

    Command<?, ?> executeInWriteTxn(Command<?, ?> c);
}
