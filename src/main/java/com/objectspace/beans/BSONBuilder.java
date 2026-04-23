package com.objectspace.beans;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * BSONBuilder - Efficient BSON serialization/deserialization using
 * MongoDB's native Document/BSON format.
 *
 * Converts SerializableBean instances to/from org.bson.Document
 * for direct MongoDB storage without intermediate JSON parsing.
 * Embeds type metadata ("_type") for polymorphic reconstruction.
 *
 * @author Tim Fitzgerald
 */
public class BSONBuilder {

  private static final Logger log = LoggerFactory.getLogger(BSONBuilder.class);
  private static final String TYPE_FIELD = "_type";

  /**
   * Serialize an object to a BSON Document.
   */
  public static Document toBSON(Object obj) {
    if (obj == null) return null;
    try {
      var doc = new Document();
      doc.put(TYPE_FIELD, obj.getClass().getName());
      writeFields(obj, doc);
      return doc;
    } catch (Exception e) {
      log.error("Failed to serialize to BSON: {}", e.getMessage());
      return null;
    }
  }

  /**
   * Serialize to raw BSON byte array for wire-efficient storage.
   */
  public static byte[] toBytes(Object obj) {
    var doc = toBSON(obj);
    if (doc == null) return new byte[0];
    var codec = new org.bson.codecs.DocumentCodec();
    var buffer = new org.bson.io.BasicOutputBuffer();
    var writer = new org.bson.BsonBinaryWriter(buffer);
    codec.encode(writer, doc, org.bson.codecs.EncoderContext.builder().build());
    writer.close();
    return buffer.toByteArray();
  }

  /**
   * Deserialize a BSON Document to its original type.
   */
  @SuppressWarnings("unchecked")
  public static <T> T fromBSON(Document doc) {
    if (doc == null) return null;
    try {
      var typeName = doc.getString(TYPE_FIELD);
      if (typeName == null) {
        log.error("BSON document missing _type field");
        return null;
      }
      var clazz = (Class<T>) Class.forName(typeName);
      return fromBSON(doc, clazz);
    } catch (Exception e) {
      log.error("Failed to deserialize BSON: {}", e.getMessage());
      return null;
    }
  }

  /**
   * Deserialize a BSON Document to a specific type.
   */
  public static <T> T fromBSON(Document doc, Class<T> clazz) {
    if (doc == null) return null;
    try {
      var obj = clazz.getDeclaredConstructor().newInstance();
      readFields(doc, obj);
      return obj;
    } catch (Exception e) {
      log.error("Failed to deserialize BSON to {}: {}", clazz.getSimpleName(), e.getMessage());
      return null;
    }
  }

  /**
   * Deserialize from raw BSON bytes.
   */
  public static <T> T fromBytes(byte[] bytes) {
    if (bytes == null || bytes.length == 0) return null;
    var reader = new org.bson.BsonBinaryReader(java.nio.ByteBuffer.wrap(bytes));
    var codec = new org.bson.codecs.DocumentCodec();
    var doc = codec.decode(reader, org.bson.codecs.DecoderContext.builder().build());
    reader.close();
    return fromBSON(doc);
  }

  // --- Internal field mapping ---

  private static void writeFields(Object obj, Document doc) throws IllegalAccessException {
    for (var clazz = obj.getClass(); clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
      for (var field : clazz.getDeclaredFields()) {
        if (Modifier.isStatic(field.getModifiers()) || Modifier.isTransient(field.getModifiers()))
          continue;
        field.setAccessible(true);
        var value = field.get(obj);
        doc.put(field.getName(), convertToBSON(value));
      }
    }
  }

  private static Object convertToBSON(Object value) throws IllegalAccessException {
    if (value == null) return null;

    // BSON native types
    if (value instanceof String || value instanceof Number
        || value instanceof Boolean || value instanceof Date
        || value instanceof org.bson.types.ObjectId) {
      return value;
    }

    // Collections -> BSON arrays
    if (value instanceof Collection<?> col) {
      var list = new ArrayList<>();
      for (var item : col) {
        list.add(convertToBSON(item));
      }
      return list;
    }

    // Maps -> embedded documents
    if (value instanceof Map<?, ?> map) {
      var doc = new Document();
      for (var entry : map.entrySet()) {
        doc.put(String.valueOf(entry.getKey()), convertToBSON(entry.getValue()));
      }
      return doc;
    }

    // Nested beans -> embedded documents with type
    if (value instanceof SerializableBean) {
      return toBSON(value);
    }

    // Fallback: store as string
    return value.toString();
  }

  @SuppressWarnings("unchecked")
  private static void readFields(Document doc, Object obj) throws Exception {
    for (var clazz = obj.getClass(); clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
      for (var field : clazz.getDeclaredFields()) {
        if (Modifier.isStatic(field.getModifiers()) || Modifier.isTransient(field.getModifiers()))
          continue;
        var name = field.getName();
        if (!doc.containsKey(name)) continue;

        field.setAccessible(true);
        var bsonValue = doc.get(name);
        field.set(obj, convertFromBSON(bsonValue, field));
      }
    }
  }

  @SuppressWarnings("unchecked")
  private static Object convertFromBSON(Object bsonValue, Field field) throws Exception {
    if (bsonValue == null) return null;
    var type = field.getType();

    // Embedded document with _type -> reconstruct bean
    if (bsonValue instanceof Document embeddedDoc) {
      if (embeddedDoc.containsKey(TYPE_FIELD)) {
        return fromBSON(embeddedDoc);
      }
      // Plain map
      if (Map.class.isAssignableFrom(type)) {
        Map<String, Object> map;
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
          map = new LinkedHashMap<>();
        } else {
          map = (Map<String, Object>) type.getDeclaredConstructor().newInstance();
        }
        for (var entry : embeddedDoc.entrySet()) {
          if (entry.getValue() instanceof Document nestedDoc && nestedDoc.containsKey(TYPE_FIELD)) {
            map.put(entry.getKey(), fromBSON(nestedDoc));
          } else {
            map.put(entry.getKey(), entry.getValue());
          }
        }
        return map;
      }
      return embeddedDoc;
    }

    // BSON arrays -> Collections
    if (bsonValue instanceof List<?> list) {
      if (Collection.class.isAssignableFrom(type)) {
        Collection<Object> col;
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
          col = new ArrayList<>();
        } else {
          col = (Collection<Object>) type.getDeclaredConstructor().newInstance();
        }
        for (var item : list) {
          if (item instanceof Document nestedDoc && nestedDoc.containsKey(TYPE_FIELD)) {
            col.add(fromBSON(nestedDoc));
          } else {
            col.add(convertPrimitive(item, field));
          }
        }
        return col;
      }
    }

    // Number conversions (BSON stores all integers as Integer or Long)
    return convertPrimitive(bsonValue, field);
  }

  private static Object convertPrimitive(Object value, Field field) {
    if (value == null) return null;
    var type = field.getType();

    if (value instanceof Number num) {
      if (type == int.class || type == Integer.class) return num.intValue();
      if (type == long.class || type == Long.class) return num.longValue();
      if (type == double.class || type == Double.class) return num.doubleValue();
      if (type == float.class || type == Float.class) return num.floatValue();
    }

    return value;
  }
}
