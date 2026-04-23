/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * StreamUtils - Stream and serialization utilities.
 *
 * @author Tim Fitzgerald
 */
public class StreamUtils {

    private StreamUtils() {
    }

    public static OutputStream translate(OutputStream os, boolean compress) throws IOException {
        return compress ? new GZIPOutputStream(os) : os;
    }

    public static InputStream translate(InputStream is, boolean compress) throws IOException {
        return compress ? new GZIPInputStream(is) : is;
    }

    public static byte[] getBytesFromObject(Object object, boolean isCompressed) throws IOException {
        try (var bout = new ByteArrayOutputStream();
             var ostrm = translate(bout, isCompressed);
             var oout = new ObjectOutputStream(ostrm)) {
            oout.writeObject(object);
            oout.flush();
            return bout.toByteArray();
        }
    }

    public static ByteArrayInputStream getBinStreamFromObject(Object object, boolean isCompressed) throws IOException {
        return new ByteArrayInputStream(getBytesFromObject(object, isCompressed));
    }

    public static ByteArrayInputStream getAsciiStreamFromObject(Object object, boolean isCompressed) throws IOException {
        return new ByteArrayInputStream(getBytesFromObject(object, isCompressed));
    }

    public static Object getObjectFromStream(ByteArrayInputStream aStream, boolean compress)
            throws ClassNotFoundException, IOException {
        return getObjectFromStream((InputStream) aStream, compress);
    }

    public static Object getObjectFromStream(InputStream aStream, boolean compress)
            throws ClassNotFoundException, IOException {
        try (var translated = translate(aStream, compress);
             var oin = new ObjectInputStream(translated)) {
            return oin.readObject();
        } catch (NullPointerException ex) {
            return null;
        }
    }

    public static Object getObjectFromByteArray(byte[] aByteArray)
            throws ClassNotFoundException, IOException {
        try (var oin = new ObjectInputStream(new ByteArrayInputStream(aByteArray))) {
            return oin.readObject();
        } catch (NullPointerException ex) {
            return null;
        }
    }

    public static void writeObjectToFile(String aFileName, Object obj) {
        var path = Path.of(aFileName);
        try (var outStream = Files.newOutputStream(path);
             var objStream = new ObjectOutputStream(outStream)) {
            objStream.writeObject(obj);
        } catch (IOException e) {
            Logger.error("StreamUtils.writeObjectToFile Failure: " + aFileName, e);
        }
    }

    public static Object readObjectFromFile(String aFileName) {
        var path = Path.of(aFileName);
        try (var inStream = Files.newInputStream(path);
             var objStream = new ObjectInputStream(inStream)) {
            return objStream.readObject();
        } catch (Exception e) {
            Logger.error("StreamUtils.readObjectFromFile Failure: " + aFileName, e);
            return null;
        }
    }
}
