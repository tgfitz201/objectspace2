/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SizedCache - Fixed size strong LRU cache backed by {@link LinkedHashMap}.
 *
 * @param <K> the key type
 * @param <V> the value type
 * @author Tim Fitzgerald
 */
public class SizedCache<K, V> extends LinkedHashMap<K, V> {

    @Serial
    private static final long serialVersionUID = 1L;

    private int maxSize;

    public SizedCache() {
        this(1000);
    }

    public SizedCache(int maxSize) {
        super(16, 0.75f, true); // access-order for LRU
        this.maxSize = maxSize;
    }

    public void setSize(int aSize) {
        this.maxSize = aSize;
    }

    public int getSize() {
        return maxSize;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > maxSize;
    }

    @Override
    public synchronized V put(K key, V value) {
        if (key == null) return null;
        return super.put(key, value);
    }

    @Override
    public synchronized V get(Object key) {
        if (key == null) return null;
        return super.get(key);
    }

    @Override
    public synchronized V remove(Object key) {
        if (key == null) return null;
        return super.remove(key);
    }
}
