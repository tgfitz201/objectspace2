package com.objectspace.beans;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * XMLBuilder - XML serialization/deserialization using Jackson XML.
 *
 * Uses the class name as the root XML element for clean, readable output.
 * Deserialization requires the target type since XML has no embedded type info.
 *
 * @author Tim Fitzgerald
 */
public class XMLBuilder {

  private static final Logger log = LoggerFactory.getLogger(XMLBuilder.class);

  private static final XmlMapper xmlMapper;

  static {
    xmlMapper = XmlMapper.builder()
        .defaultUseWrapper(true)
        .configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, false)
        .configure(SerializationFeature.INDENT_OUTPUT, true)
        .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
        .build();
  }

  public static XmlMapper getMapper() {
    return xmlMapper;
  }

  public static String toXML(Object o) {
    try {
      return xmlMapper.writeValueAsString(o);
    } catch (JsonProcessingException e) {
      log.error("Failed to serialize to XML: {}", e.getMessage());
      return "";
    }
  }

  public static Object fromXML(String xml) {
    try {
      return xmlMapper.readValue(xml, Object.class);
    } catch (JsonProcessingException e) {
      log.error("Failed to deserialize XML: {}", e.getMessage());
      return null;
    }
  }

  public static <T> T fromXML(String xml, Class<T> clazz) {
    try {
      return xmlMapper.readValue(xml, clazz);
    } catch (JsonProcessingException e) {
      log.error("Failed to deserialize XML to {}: {}", clazz.getSimpleName(), e.getMessage());
      return null;
    }
  }
}
