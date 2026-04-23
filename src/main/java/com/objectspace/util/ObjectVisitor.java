/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * ObjectVisitor - Visitor pattern for object graph traversal.
 *
 * @author Tim Fitzgerald
 */
public class ObjectVisitor {

    public boolean accept(Object o, Class<?> type, int depth) {
        return true;
    }

    public void visit(Object o, Class<?> type, int depth) {
        // default no-op
    }

    public void visitAll(Object o) {
        var visited = new IdentityHashMap<Object, Boolean>();
        visitAll(o, o.getClass(), 0, visited);
    }

    protected void visitAll(Object o, Class<?> type, int depth, Map<Object, Boolean> visited) {
        if (o == null) return;
        if (visited.containsKey(o)) return;
        visited.put(o, Boolean.TRUE);

        if (accept(o, type, depth)) {
            visit(o, type, depth);
        }

        if (type.isArray()) {
            int length = Array.getLength(o);
            for (var i = 0; i < length; i++) {
                var element = Array.get(o, i);
                if (element != null) {
                    visitAll(element, element.getClass(), depth + 1, visited);
                }
            }
        } else if (o instanceof Collection<?> col) {
            for (var element : col) {
                if (element != null) {
                    visitAll(element, element.getClass(), depth + 1, visited);
                }
            }
        } else {
            for (var currentType = type; currentType != null; currentType = currentType.getSuperclass()) {
                for (var field : currentType.getDeclaredFields()) {
                    if (!field.canAccess(o)) field.setAccessible(true);
                    try {
                        var subObj = field.get(o);
                        if (subObj != null) {
                            visitAll(subObj, subObj.getClass(), depth + 1, visited);
                        }
                    } catch (Exception e) {
                        // skip inaccessible fields
                    }
                }
            }
        }
    }
}
