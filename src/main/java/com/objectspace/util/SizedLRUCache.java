/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.io.Serial;
import java.io.Serializable;
import java.lang.ref.SoftReference;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SizedLRUCache - Fixed size LRU cache with soft-reference values
 * and access tracking.
 *
 * <p>Modernized to remove the WebLogic dependency and the external
 * SerializableBean coupling. Values are stored as {@link SoftReference}s
 * so the GC can reclaim them under memory pressure.
 *
 * @author Tim Fitzgerald
 */
public class SizedLRUCache<V extends Serializable> extends LinkedHashMap<String, V> {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final float LOAD_FACTOR = 0.75f;

    private int cacheSize;
    private final LinkedHashMap<String, LRUEntry<V>> map;

    public SizedLRUCache(int cacheSize) {
        this.cacheSize = cacheSize;
        int capacity = (int) Math.ceil(cacheSize / LOAD_FACTOR) + 1;
        map = new LinkedHashMap<>(capacity, LOAD_FACTOR, true) {
            @Serial
            private static final long serialVersionUID = 1L;

            @Override
            protected boolean removeEldestEntry(Map.Entry<String, LRUEntry<V>> eldest) {
                return size() > SizedLRUCache.this.cacheSize;
            }
        };
    }

    public void setCacheSize(int aSize) {
        this.cacheSize = aSize;
    }

    public int getCacheSize() {
        return cacheSize;
    }

    @Override
    public synchronized V put(String key, V value) {
        var existing = map.get(key);
        if (existing == null) {
            map.put(key, new LRUEntry<>(value));
            return null;
        }
        var prev = existing.getValue();
        existing.setValue(value);
        return prev;
    }

    @Override
    public synchronized V get(Object key) {
        if (key == null) return null;
        var entry = map.get(key);
        if (entry == null) return null;

        var value = entry.getValue();
        if (value == null) {
            map.remove(key);
            return null;
        }
        entry.recordAccess();
        return value;
    }

    @Override
    public synchronized V remove(Object key) {
        var entry = map.remove(key);
        return entry != null ? entry.getValue() : null;
    }

    /**
     * Internal wrapper that holds a soft reference plus access metadata.
     */
    private static class LRUEntry<V extends Serializable> {
        private long time;
        private long accessCount;
        private SoftReference<V> value;

        LRUEntry(V ref) {
            this.time = System.currentTimeMillis();
            this.accessCount = 0;
            this.value = new SoftReference<>(ref);
        }

        V getValue() {
            return value.get();
        }

        void setValue(V v) {
            this.value = new SoftReference<>(v);
            this.time = System.currentTimeMillis();
        }

        void recordAccess() {
            this.time = System.currentTimeMillis();
            this.accessCount++;
        }
    }
}
