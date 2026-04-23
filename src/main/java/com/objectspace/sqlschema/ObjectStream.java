/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlschema;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * ObjectStream - Schema related stream management.
 *
 * @author Tim Fitzgerald
 */
public class ObjectStream {

    public static ByteArrayInputStream getBinStreamFromObject(Object object,
                                                               boolean isCompressed) throws IOException {
        try (var bout = new ByteArrayOutputStream()) {
            var ostrm = translate(bout, isCompressed);
            try (var oout = new ObjectOutputStream(ostrm)) {
                oout.writeObject(object);
                oout.flush();
            }
            return new ByteArrayInputStream(bout.toByteArray());
        }
    }

    public static ByteArrayInputStream getBinStreamFromObject(Object object,
                                                               boolean isCompressed, String encryptKey) throws IOException {
        try (var bout = new ByteArrayOutputStream()) {
            var ostrm = translate(bout, isCompressed);
            try (var oout = new ObjectOutputStream(ostrm)) {
                oout.writeObject(object);
                oout.flush();
            }
            return new ByteArrayInputStream(bout.toByteArray());
        }
    }

    public static Object getObjectFromStream(InputStream aStream, boolean compress)
            throws ClassNotFoundException, IOException {
        try {
            var translatedStream = translate(aStream, compress);
            try (var oin = new ObjectInputStream(translatedStream)) {
                return oin.readObject();
            }
        } catch (NullPointerException ex) {
            return null;
        }
    }

    public static OutputStream translate(OutputStream os, boolean compress)
            throws IOException {
        if (compress) {
            return new GZIPOutputStream(os);
        }
        return os;
    }

    public static InputStream translate(InputStream is, boolean compress)
            throws IOException {
        if (compress) {
            return new GZIPInputStream(is);
        }
        return is;
    }
}
