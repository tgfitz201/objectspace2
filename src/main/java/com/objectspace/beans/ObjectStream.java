/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.beans;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * ObjectStream - Schema related stream management
 *
 * @author Tim Fitzgerald
 */
public class ObjectStream {

  private static volatile ObjectStream instance;
  protected boolean compress;
  protected boolean encrypt;
  protected boolean xml;

  public ObjectStream(boolean xml, boolean compress, boolean encrypt) {
    this.xml = xml;
    this.compress = compress;
    this.encrypt = encrypt;
  }

  public static ObjectStream get() {
    if (instance == null) {
      synchronized (ObjectStream.class) {
        if (instance == null) {
          instance = new ObjectStream(false, false, false);
        }
      }
    }
    return instance;
  }

  public boolean isCompress() {
    return compress;
  }

  public void setCompress(boolean compress) {
    this.compress = compress;
  }

  public boolean isEncrypt() {
    return encrypt;
  }

  public void setEncrypt(boolean encrypt) {
    this.encrypt = encrypt;
  }

  public boolean isXml() {
    return xml;
  }

  public void setXml(boolean xml) {
    this.xml = xml;
  }

  public byte[] getByteArray(Object object) throws IOException {
    try (var bout = new ByteArrayOutputStream();
         var ostrm = translate(bout);
         var oout = new ObjectOutputStream(ostrm)) {
      oout.writeObject(object);
      oout.flush();
      return bout.toByteArray();
    }
  }

  public ByteArrayInputStream getBinStreamFromObject(Object o) throws IOException {
    return new ByteArrayInputStream(getByteArray(o));
  }

  public OutputStream translate(OutputStream os) throws IOException {
    if (compress) {
      return new GZIPOutputStream(os);
    }
    return os;
  }

  public InputStream translate(InputStream is) throws IOException {
    if (compress) {
      return new GZIPInputStream(is);
    }
    return is;
  }

  public InputStream buildInputStream(byte[] arg) throws IOException {
    var bis = new ByteArrayInputStream(arg);
    if (compress) {
      return new GZIPInputStream(bis);
    }
    return bis;
  }
}
