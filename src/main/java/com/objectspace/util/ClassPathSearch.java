/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * ClassPathSearch - Search classpath for a given file.
 *
 * @author Tim Fitzgerald
 */
public class ClassPathSearch {

    private ClassPathSearch() {
    }

    public static String getClassPath() {
        return System.getProperty("java.class.path", "");
    }

    public static String getFilePath(String fileName) {
        var pathSep = File.pathSeparator;
        var entries = getClassPath().split(pathSep);

        Logger.trace("classpath= " + getClassPath());
        for (var dir : entries) {
            var candidate = Path.of(dir, fileName);
            if (Files.isReadable(candidate)) {
                Logger.trace("FoundFile:" + fileName + " InDir:" + dir);
                return candidate.toString();
            }
        }
        return null;
    }
}
