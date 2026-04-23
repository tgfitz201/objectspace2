package com.objectspace.beans;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JSONBuilder - JSON serialization/deserialization using Jackson.
 *
 * Configured with polymorphic type handling so that deserialization
 * reconstructs the original concrete type. Type info is embedded as
 * a "@class" property in the JSON output.
 *
 * @author Tim Fitzgerald
 */
public class JSONBuilder {

  private static final Logger log = LoggerFactory.getLogger(JSONBuilder.class);

  private static final ObjectMapper jsonMapper;

  static {
    var ptv = BasicPolymorphicTypeValidator.builder()
        .allowIfBaseType(SerializableBean.class)
        .allowIfSubType("com.objectspace.")
        .allowIfSubType("cards.")
        .allowIfSubType("java.")
        .build();

    jsonMapper = new ObjectMapper();
    jsonMapper.configure(SerializationFeature.INDENT_OUTPUT, true);
    jsonMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    jsonMapper.activateDefaultTyping(ptv, ObjectMapper.DefaultTyping.NON_FINAL_AND_ENUMS);
  }

  public static ObjectMapper getMapper() {
    return jsonMapper;
  }

  public static String toJSON(Object o) {
    try {
      return jsonMapper.writeValueAsString(o);
    } catch (JsonProcessingException e) {
      log.error("Failed to serialize to JSON: {}", e.getMessage());
      return "";
    }
  }

  public static Object fromJSON(String json) {
    try {
      return jsonMapper.readValue(json, Object.class);
    } catch (JsonProcessingException e) {
      log.error("Failed to deserialize JSON: {}", e.getMessage());
      return null;
    }
  }

  public static <T> T fromJSON(String json, Class<T> clazz) {
    try {
      return jsonMapper.readValue(json, clazz);
    } catch (JsonProcessingException e) {
      log.error("Failed to deserialize JSON to {}: {}", clazz.getSimpleName(), e.getMessage());
      return null;
    }
  }
}
