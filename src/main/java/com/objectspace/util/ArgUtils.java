/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * ArgUtils - Argument parsing utilities.
 *
 * @author Tim Fitzgerald
 */
public class ArgUtils {

    private static final Pattern DELIMITER = Pattern.compile("[, \\t]+");

    private ArgUtils() {
    }

    // --- Primitive parsers ---

    public static boolean getboolean(String value, boolean defaultVal) {
        if (value == null) return defaultVal;
        try {
            return Boolean.parseBoolean(value);
        } catch (Exception e) {
            return defaultVal;
        }
    }

    public static int getint(String value, int defaultVal) {
        if (value == null) return defaultVal;
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultVal;
        }
    }

    public static long getlong(String value, long defaultVal) {
        if (value == null) return defaultVal;
        try {
            return Long.parseLong(value);
        } catch (Exception e) {
            return defaultVal;
        }
    }

    public static float getfloat(String value, float defaultVal) {
        if (value == null) return defaultVal;
        try {
            return Float.parseFloat(value);
        } catch (Exception e) {
            return defaultVal;
        }
    }

    public static double getdouble(String value, double defaultVal) {
        if (value == null) return defaultVal;
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return defaultVal;
        }
    }

    // --- Object parsers ---

    public static String getString(String value, String defaultVal) {
        return value != null ? value : defaultVal;
    }

    public static ArrayList<String> getStringList(String value, ArrayList<String> defaultVal) {
        if (value == null) return defaultVal;
        var values = new ArrayList<>(List.of(DELIMITER.split(value)));
        values.removeIf(String::isEmpty);
        return values;
    }

    public static String[] getArray(String value, String[] defaultVal) {
        if (value == null) return defaultVal;
        return DELIMITER.splitAsStream(value)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
    }

    public static Boolean getBoolean(String value, Boolean defaultVal) {
        try {
            return Boolean.valueOf(value);
        } catch (Exception e) {
            return defaultVal;
        }
    }

    public static Integer getInt(String value, Integer defaultVal) {
        try {
            return Integer.valueOf(value);
        } catch (Exception e) {
            return defaultVal;
        }
    }

    public static Long getLong(String value, Long defaultVal) {
        try {
            return Long.valueOf(value);
        } catch (Exception e) {
            return defaultVal;
        }
    }

    public static Float getFloat(String value, Float defaultVal) {
        try {
            return Float.valueOf(value);
        } catch (Exception e) {
            return defaultVal;
        }
    }

    public static Double getDouble(String value, Double defaultVal) {
        try {
            return Double.valueOf(value);
        } catch (Exception e) {
            return defaultVal;
        }
    }
}
