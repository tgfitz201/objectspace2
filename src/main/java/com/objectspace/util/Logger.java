/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import org.slf4j.LoggerFactory;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Logger - Thin wrapper around SLF4J.
 *
 * <p>Delegates to an SLF4J logger so that the logging back-end (Logback,
 * Log4j2, etc.) is determined at deployment time via the classpath.
 * Configuration is now handled through the SLF4J provider (e.g.
 * logback-spring.xml) rather than the legacy Properties-based init().
 *
 * @author Tim Fitzgerald
 */
public class Logger {

    private static final org.slf4j.Logger log =
            LoggerFactory.getLogger("com.objectspace");

    private Logger() {
        // utility class
    }

    /**
     * Legacy init method retained for source compatibility.
     * Configuration should now be done via SLF4J/Logback config files.
     *
     * @param props ignored -- kept only for backward compatibility
     */
    @SuppressWarnings("unused")
    public static void init(java.util.Properties props) {
        log.info("Logger.init() called -- configure logging via SLF4J provider (e.g. logback-spring.xml)");
    }

    public static void warn(String message) {
        log.warn(message);
    }

    public static void trace(String message) {
        log.trace(message);
    }

    public static boolean traceEnabled() {
        return log.isTraceEnabled();
    }

    public static void trace(String message, Exception anException) {
        log.trace(message, anException);
    }

    public static void warn(String message, Exception anException) {
        log.warn(message, anException);
    }

    public static void error(String message, Exception anException) {
        log.error(message, anException);
    }

    public static void error(String message) {
        log.error(message);
    }

    /**
     * Gets an exception's stack trace as a String.
     *
     * @param e the exception
     * @return the stack trace of the exception
     */
    public static String getStackTraceAsString(Exception e) {
        var sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw, true));
        return sw.toString();
    }
}
