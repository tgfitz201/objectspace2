/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PropUtils - Property file load and parsing.
 *
 * @author Tim Fitzgerald
 */
public class PropUtils {

    private static final Map<String, Properties> pCache = new ConcurrentHashMap<>();
    private static boolean cache = true;

    private PropUtils() {
    }

    // --- List / Array parsers ---

    public static ArrayList<String> getList(String key, ArrayList<String> defaultVal, Properties props) {
        var value = props.getProperty(key);
        return ArgUtils.getStringList(value, defaultVal);
    }

    public static String[] getArray(String key, String[] defaultVal, Properties props) {
        var value = props.getProperty(key);
        return ArgUtils.getArray(value, defaultVal);
    }

    public static ArrayList<String> getCollection(String key, ArrayList<String> defaultVal, Properties props) {
        var value = props.getProperty(key);
        return ArgUtils.getStringList(value, defaultVal);
    }

    // --- Primitive parsers ---

    public static boolean getboolean(String key, boolean defaultVal, Properties props) {
        return ArgUtils.getboolean(props.getProperty(key), defaultVal);
    }

    public static int getint(String key, int defaultVal, Properties props) {
        return ArgUtils.getint(props.getProperty(key), defaultVal);
    }

    public static long getlong(String key, long defaultVal, Properties props) {
        return ArgUtils.getlong(props.getProperty(key), defaultVal);
    }

    public static float getfloat(String key, float defaultVal, Properties props) {
        return ArgUtils.getfloat(props.getProperty(key), defaultVal);
    }

    public static double getdouble(String key, double defaultVal, Properties props) {
        return ArgUtils.getdouble(props.getProperty(key), defaultVal);
    }

    // --- Object parsers ---

    public static String getString(String key, String defaultKey, Properties props) {
        var value = props.getProperty(key);
        return value != null ? value : defaultKey;
    }

    public static Boolean getBoolean(String key, Boolean defaultVal, Properties props) {
        return ArgUtils.getBoolean(props.getProperty(key), defaultVal);
    }

    public static Integer getInt(String key, Integer defaultVal, Properties props) {
        return ArgUtils.getInt(props.getProperty(key), defaultVal);
    }

    public static Long getlong(String key, Long defaultVal, Properties props) {
        return ArgUtils.getLong(props.getProperty(key), defaultVal);
    }

    public static Float getFloat(String key, Float defaultVal, Properties props) {
        return ArgUtils.getFloat(props.getProperty(key), defaultVal);
    }

    /**
     * getFromKey - Try to load properties from cache, classpath, and resource.
     */
    public static Properties getFromKey(String key) {
        var pname = key + ".properties";
        if (cache) {
            var cached = pCache.get(pname);
            if (cached != null) return cached;
        }
        var p = getPropertiesFromClasspath(pname);
        if (p == null) p = getPropertiesFromResource(pname);
        return p;
    }

    /**
     * Load properties from a file found on the classpath.
     */
    public static Properties getPropertiesFromClasspath(String pathname) {
        try {
            var fullPathName = ClassPathSearch.getFilePath(pathname);
            if (fullPathName == null) return null;

            if (cache) {
                var cached = pCache.get(fullPathName);
                if (cached != null) return cached;
            }

            var props = new Properties();
            try (var reader = Files.newBufferedReader(Path.of(fullPathName))) {
                props.load(reader);
            }

            if (cache) pCache.put(fullPathName, props);
            return props;
        } catch (IOException e) {
            Logger.error("Failed to load properties from classpath: " + pathname, e);
            return null;
        }
    }

    /**
     * Load properties from a classpath resource.
     */
    public static Properties getPropertiesFromResource(String rname) {
        try {
            if (cache) {
                var cached = pCache.get(rname);
                if (cached != null) return cached;
            }

            try (var is = PropUtils.class.getResourceAsStream(rname)) {
                if (is == null) return null;
                var props = new Properties();
                props.load(is);
                if (cache) pCache.put(rname, props);
                return props;
            }
        } catch (IOException e) {
            Logger.error("Failed to load properties from resource: " + rname, e);
            return null;
        }
    }
}
