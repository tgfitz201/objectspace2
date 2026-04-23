/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * ObjectUtils - Generic object utilities.
 *
 * @author Tim Fitzgerald
 */
public class ObjectUtils {

    private static final Class<?>[] intArg = {Integer.TYPE};
    private static final Object[] zeroArg = {0};
    private static final String EMPTY_STRING = "";

    private ObjectUtils() {
    }

    public Collection<Object> getTypes(Object obj, final Class<?> aType) {
        var result = new ArrayList<>();
        var visitor = new ObjectVisitor() {
            @Override
            public boolean accept(Object o, Class<?> type, int depth) {
                return o.getClass() == aType;
            }

            @Override
            public void visit(Object o, Class<?> type, int depth) {
                result.add(o);
            }
        };
        visitor.visitAll(obj);
        return result;
    }

    public static List<Class<?>> getClasses(Class<?> aClass) {
        var result = new ArrayList<Class<?>>();
        try {
            for (var current = aClass; current != null; current = current.getSuperclass()) {
                result.addFirst(current);
            }
        } catch (Exception e) {
            Logger.trace("getClasses:" + e, e);
        }
        return result;
    }

    /**
     * Construct and return an "empty" instance of a class.
     */
    @SuppressWarnings("deprecation")
    public static Object emptyInstance(Class<?> instanceClass) {
        Object instance = null;
        Logger.trace("emptyInstance of " + instanceClass);

        try {
            // Try the no-arg constructor
            try {
                instance = instanceClass.getDeclaredConstructor().newInstance();
            } catch (NoSuchMethodException | InstantiationException | IllegalAccessException e) {
                // fall through
            }

            // If that failed, try an int constructor
            if (instance == null) {
                try {
                    Logger.trace("Default constructor for " + instanceClass
                            + " failed. Trying int constructor...");
                    var constructor = instanceClass.getConstructor(intArg);
                    instance = constructor.newInstance(zeroArg);
                } catch (Exception e) {
                    Logger.trace("Return null due to exception", e);
                    return null;
                }
            }

            // For all fields of the instance
            for (var field : instanceClass.getDeclaredFields()) {
                var modifier = field.getModifiers();
                if (Modifier.isStatic(modifier)) continue;

                var fieldType = field.getType();
                if (fieldType.isPrimitive()) continue;

                field.setAccessible(true);
                if (fieldType.equals(String.class)) {
                    field.set(instance, EMPTY_STRING);
                } else if (fieldType.isArray()) {
                    field.set(instance, Array.newInstance(fieldType.getComponentType(), 0));
                } else {
                    field.set(instance, emptyInstance(fieldType));
                }
            }
        } catch (Exception e) {
            Logger.trace("Can't instantiate empty instance for " + instanceClass, e);
        }
        return instance;
    }

    /**
     * Formatted object toString. Presents members in a formatted string.
     */
    public static String toString(Object object) {
        var buf = new StringBuilder(256);
        itemToString(object, buf, 0, new IdentityHashMap<>());
        return buf.toString();
    }

    private static void itemToString(Object o, StringBuilder buf, int indent, Map<Object, Object> visited) {
        if (o == null) {
            buf.append("null");
            return;
        }

        if (isSimpleType(o)) {
            buf.append('"').append(o).append('"');
            return;
        }

        if (visited.containsKey(o)) {
            buf.append("<Visited>");
            return;
        }

        visited.put(o, o);
        var fieldType = o.getClass();

        if (fieldType.isArray()) {
            arrayToString(o, buf, indent, visited);
        } else {
            var subFields = fieldType.getDeclaredFields();
            boolean hasInstanceFields = false;
            for (var f : subFields) {
                if (!Modifier.isStatic(f.getModifiers())) {
                    hasInstanceFields = true;
                    break;
                }
            }
            if (hasInstanceFields) {
                classToString(o, buf, indent, visited);
            } else {
                buf.append(o);
            }
        }
    }

    private static boolean isSimpleType(Object o) {
        return o instanceof String || o instanceof Boolean || o instanceof Byte
                || o instanceof Character || o instanceof java.util.Date || o instanceof Number;
    }

    private static String getSpaces(int indent) {
        return " ".repeat(indent);
    }

    private static void classToString(Object object, StringBuilder buf, int indent, Map<Object, Object> visited) {
        var objClass = object.getClass();
        var baseSpace = getSpaces(indent);
        var indentSpace = getSpaces(indent + 2);

        buf.append(objClass).append("<").append(object.hashCode()).append(">\n");
        buf.append(baseSpace).append("{\n");

        for (var field : objClass.getDeclaredFields()) {
            if (!field.canAccess(object)) field.setAccessible(true);
            if (Modifier.isStatic(field.getModifiers())) continue;

            buf.append(indentSpace).append(field.getName()).append(" = ");

            Object value;
            try {
                value = field.get(object);
            } catch (IllegalAccessException e) {
                Logger.warn(e.getMessage());
                value = "<Access Denied!>";
            }
            itemToString(value, buf, indent + 2, visited);
            buf.append(";\n");
        }

        buf.append(baseSpace).append("}");
    }

    private static void arrayToString(Object object, StringBuilder buf, int indent, Map<Object, Object> visited) {
        var objClass = object.getClass();
        var baseSpace = getSpaces(indent);
        var indentSpace = getSpaces(indent + 2);
        int length = Array.getLength(object);

        buf.append(objClass.getComponentType().getName());

        boolean isPrimitive = objClass.getComponentType().isPrimitive();
        var sep = isPrimitive ? "" : "\n" + indentSpace;
        var sep2 = isPrimitive ? "," : ",\n" + indentSpace;
        var end = isPrimitive ? "" : "\n" + baseSpace;

        if (!isPrimitive) {
            buf.append("\n").append(baseSpace);
        }

        buf.append("[");
        for (var e = 0; e < length; e++) {
            buf.append(sep);
            if (e > 0) sep = sep2;
            itemToString(Array.get(object, e), buf, indent + 2, visited);
        }
        buf.append(end).append(']');
    }
}
