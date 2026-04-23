/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * File load and parsing utilities.
 *
 * @author Tim Fitzgerald
 */
public class FileUtils {

    private FileUtils() {
    }

    public static InputStream getStream(String name) {
        return FileUtils.class.getResourceAsStream(name);
    }

    /**
     * Loads a Properties object from a classpath resource.
     */
    public static Properties getProperties(String pname) {
        try (var is = FileUtils.class.getResourceAsStream(pname + ".properties")) {
            if (is == null) {
                Logger.warn("Resource not found: " + pname + ".properties");
                return null;
            }
            var props = new Properties();
            props.load(is);
            return props;
        } catch (IOException e) {
            Logger.error("Failed to load properties: " + pname, e);
            return null;
        }
    }
}
