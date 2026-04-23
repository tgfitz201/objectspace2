/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.io.Serial;
import java.util.HashMap;

/**
 * EmptyMap - HashMap that returns an empty string instead of null.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public class EmptyMap<K, V> extends HashMap<K, V> {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String EMPTY_STRING = "";

    @Override
    @SuppressWarnings("unchecked")
    public synchronized V get(Object key) {
        var value = super.get(key);
        return value != null ? value : (V) EMPTY_STRING;
    }
}
