/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.util.concurrent.TimeUnit;

/**
 * Semaphore - Thin wrapper around {@link java.util.concurrent.Semaphore}
 * providing the legacy up/down API.
 *
 * @author Tim Fitzgerald
 */
public class Semaphore {

    private final java.util.concurrent.Semaphore delegate;

    /**
     * Creates a new semaphore with an arbitrary initial value.
     *
     * @param max initial number of permits
     */
    public Semaphore(int max) {
        delegate = new java.util.concurrent.Semaphore(max, true);
    }

    /**
     * Creates a new semaphore with the initial value of 1.
     */
    public Semaphore() {
        this(1);
    }

    /**
     * Performs the <i>UP</i> (release) operation.
     */
    public void up() {
        delegate.release();
    }

    /**
     * Performs the <i>DOWN</i> (acquire) operation.
     * Blocks until a permit is available.
     */
    public void down() {
        delegate.acquireUninterruptibly();
    }

    /**
     * Performs the <i>DOWN</i> operation with a timeout.
     *
     * @param timeout timeout in milliseconds
     * @throws InterruptedException if the timeout expires before a permit is available
     */
    public void down(long timeout) throws InterruptedException {
        if (!delegate.tryAcquire(timeout, TimeUnit.MILLISECONDS)) {
            throw new InterruptedException("Semaphore acquire timed out after " + timeout + " ms");
        }
    }
}
