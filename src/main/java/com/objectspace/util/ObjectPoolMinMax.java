/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * An ObjectPool with min/max bounds allows a program to reuse objects rather
 * than constantly creating them, with configurable sizing.
 *
 * <p>Modernized to use {@link ConcurrentLinkedDeque} instead of the legacy
 * {@code java.util.Stack}.
 *
 * @author Tim Fitzgerald
 */
public abstract class ObjectPoolMinMax {

    protected List<Object> thePool;
    protected Deque<Object> theStack;
    protected boolean waitForObjects = true;
    protected String theObjectName = "unknown";
    protected int minObjects;
    protected int maxObjects;
    protected int increment;

    /**
     * Creates an object pool with min/max bounds.
     */
    public ObjectPoolMinMax(int minObjects, int maxObjects, int increment) {
        this.minObjects = minObjects;
        this.maxObjects = maxObjects;
        this.increment = increment;
    }

    /**
     * Empty constructor.
     */
    public ObjectPoolMinMax() {
    }

    /**
     * Adds the indicated number of objects to the pool.
     *
     * @param count the number of objects to add
     */
    public synchronized void addObjects(int count) {
        if (thePool == null) {
            thePool = new ArrayList<>();
            theStack = new ConcurrentLinkedDeque<>();
        }
        for (var i = 0; i < count; i++) {
            var obj = createObject();
            thePool.add(obj);
            theStack.push(obj);
        }
        notifyAll();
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
     * @return the object from the pool
     * @throws InterruptedException if interrupted while waiting
     */
    protected synchronized Object getObject() throws InterruptedException {
        Object theObj = theStack.pollFirst();
        if (theObj != null) {
            return theObj;
        }

        if (maxObjects > thePool.size()) {
            try {
                Logger.trace("Incrementing Pool");
                int diff = maxObjects - thePool.size();
                addObjects(Math.min(diff, increment));
            } catch (Exception e) {
                Logger.error("ObjectPool>>Exception IncrementingPool", e);
                return null;
            }
            return theStack.pop();
        }

        var ex = new GenException("OutOfObjects in Pool");
        Logger.trace("OutOfObjects in Pool", ex);
        throw ex;
    }

    /**
     * Returns an object to the pool.
     *
     * @param object the object to be returned
     */
    protected synchronized void returnObject(Object object) {
        theStack.push(object);
        notify();
    }

    /**
     * Returns the size of the pool.
     *
     * @return the pool size
     */
    public int getPoolSize() {
        return thePool == null ? 0 : thePool.size();
    }

    /**
     * Returns the number of objects currently available.
     *
     * @return the number of unused objects
     */
    public int getAvailableObjects() {
        return theStack == null ? 0 : theStack.size();
    }

    /**
     * Returns whether the pool will wait for objects when none are available.
     *
     * @return true if getObject will block
     */
    public boolean willWaitForObjects() {
        return waitForObjects;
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
    protected synchronized void cleanup() {
        if (thePool != null) {
            thePool.forEach(this::cleanupObject);
            thePool = null;
            theStack = null;
            notifyAll();
        }
    }
}
