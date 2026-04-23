/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.io.PrintWriter;
import java.io.Serial;
import java.io.StringWriter;

/**
 * GenException - Generic central tracking point for Exception management,
 * using a RuntimeException wrapper.
 *
 * @author Tim Fitzgerald
 */
public class GenException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private int errorCode;

    public GenException() {
        super();
    }

    public GenException(Exception e) {
        super(e);
    }

    public GenException(String message) {
        super(message);
    }

    public GenException(String message, Exception cause) {
        super(message, cause);
    }

    public void setErrorCode(int aValue) {
        this.errorCode = aValue;
    }

    public int getErrorCode() {
        return errorCode;
    }

    @Override
    public String toString() {
        var sb = new StringBuilder(getMessage() != null ? getMessage() : "");
        if (getCause() != null) {
            sb.append(":").append(getCause()).append(":");
        }
        return sb.toString();
    }

    public String getStackTraceAsString() {
        var sw = new StringWriter();
        printStackTrace(new PrintWriter(sw, true));
        return sw.toString();
    }
}
