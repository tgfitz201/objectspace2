package com.objectspace.beans;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * CloneStream - Deep Clone an Object by Streaming
 */
public class CloneStream {

  private static final Logger log = LoggerFactory.getLogger(CloneStream.class);

  /**
   * Returns a copy of the object, or null if the object cannot
   * be serialized.
   */
  public static Object copy(Object orig) {
    Object obj = null;
    try (var bos = new ByteArrayOutputStream();
         var out = new ObjectOutputStream(bos)) {
      out.writeObject(orig);
      out.flush();

      try (var in = new ObjectInputStream(
              new ByteArrayInputStream(bos.toByteArray()))) {
        obj = in.readObject();
      }
    } catch (IOException e) {
      log.error("Failed to clone object via serialization", e);
    } catch (ClassNotFoundException cnfe) {
      log.error("Class not found during deserialization", cnfe);
    }
    return obj;
  }
}
