/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * An ObjectPool allows a program to reuse objects rather than constantly
 * creating them.
 *
 * <p>Modernized to use {@link BlockingQueue} from java.util.concurrent
 * instead of hand-rolled synchronization.
 *
 * @author Tim Fitzgerald
 */
public abstract class ObjectPool {

    private BlockingQueue<Object> pool;
    private final AtomicInteger poolCapacity = new AtomicInteger(0);
    private final AtomicBoolean empty = new AtomicBoolean(false);
    protected boolean waitForObjects = false;
    protected boolean allocateAsNeeded = false;
    protected String theObjectName = "unknown";

    /**
     * Creates an empty object pool.
     */
    protected ObjectPool() {
    }

    /**
     * Adds the indicated number of objects to the pool.
     *
     * @param count the number of objects to add
     */
    public synchronized void addObjects(int count) {
        if (empty.get()) return;
        if (pool == null) {
            pool = new ArrayBlockingQueue<>(count * 4);
        }
        for (var i = 0; i < count; i++) {
            pool.offer(createObject());
        }
        poolCapacity.addAndGet(count);
    }

    /**
     * Creates an object. This is used to add objects to the pool.
     *
     * @return the newly created object
     */
    protected abstract Object createObject();

    /**
     * Cleanup an existing object.
     *
     * @param object the object to be cleaned up
     */
    protected abstract void cleanupObject(Object object);

    /**
     * Gets an object from the pool.
     *
     * @return the object from the pool, or null if unavailable
     * @throws InterruptedException if interrupted while waiting
     */
    protected Object getObject() throws InterruptedException {
        if (empty.get()) {
            Logger.trace("GetObject called on Empty ObjectPool");
            return null;
        }

        var obj = pool.poll();
        if (obj != null) {
            return obj;
        }

        if (allocateAsNeeded) {
            try {
                addObjects(Math.max(poolCapacity.get(), 1));
            } catch (Exception e) {
                Logger.error("ObjectPool>>Exception Allocating", e);
                return null;
            }
            return pool.poll();
        } else if (waitForObjects) {
            long startTime = System.currentTimeMillis();
            obj = pool.take(); // blocks
            long elapsed = System.currentTimeMillis() - startTime;
            if (elapsed > 3000) {
                Logger.trace("Waited " + elapsed + " milliseconds for a " + theObjectName);
            }
            return obj;
        } else {
            Logger.trace("OutOfObjects in Pool");
        }
        return null;
    }

    /**
     * Returns an object to the pool.
     *
     * @param object the object to be returned
     */
    protected void returnObject(Object object) {
        if (empty.get()) {
            cleanupObject(object);
            return;
        }
        pool.offer(object);
    }

    /**
     * Returns the total capacity of the pool.
     *
     * @return the pool capacity
     */
    public int getPoolSize() {
        return poolCapacity.get();
    }

    /**
     * Returns the number of objects currently available.
     *
     * @return the number of unused objects
     */
    public int getAvailableObjects() {
        return pool == null ? 0 : pool.size();
    }

    /**
     * Returns whether the pool will wait for objects to be returned when
     * none are available.
     *
     * @return true if getObject will block when no objects are available
     */
    public boolean willWaitForObjects() {
        return waitForObjects;
    }

    /**
     * Returns whether the pool will allocate new objects when none are
     * available.
     *
     * @return true if getObject will create new objects
     */
    public boolean willAllocateAsNeeded() {
        return allocateAsNeeded;
    }

    /**
     * Returns the name of the objects held by this pool.
     *
     * @return the object name
     */
    public String getObjectName() {
        return theObjectName;
    }

    /**
     * Releases all objects and marks the pool as empty.
     */
    protected void cleanup() {
        if (empty.compareAndSet(false, true) && pool != null) {
            pool.forEach(this::cleanupObject);
            pool.clear();
        }
    }
}
