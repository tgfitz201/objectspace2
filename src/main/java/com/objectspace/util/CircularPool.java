/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * CircularPool
 *
 * <p>A CircularPool allows a program to reuse frequently allocated temporary
 * objects rather than constantly re-creating them.
 *
 * @author Tim Fitzgerald
 */
public class CircularPool {

    private final AtomicInteger last = new AtomicInteger(0);
    private final int maxPool;
    private final Object[] theObjects;

    public CircularPool(Class<?> aClass, int poolSize) {
        maxPool = poolSize;
        theObjects = new Object[maxPool];
        Logger.trace("CircularPoolAlloc:" + aClass.getName() + ":" + maxPool + ":" + Instant.now());
        try {
            var constructor = aClass.getDeclaredConstructor();
            for (var i = 0; i < maxPool; i++) {
                theObjects[i] = constructor.newInstance();
            }
        } catch (NoSuchMethodException | InstantiationException |
                 IllegalAccessException | InvocationTargetException e) {
            Logger.error("Failed to allocate CircularPool for " + aClass.getName(), e);
        }
        Logger.trace("Allocated:" + Instant.now());
    }

    public Object get() {
        int index = last.getAndUpdate(i -> (i + 1) % maxPool);
        return theObjects[index];
    }
}
