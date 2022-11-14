package org.weasis.manager.back.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class JsonUtil {

  private JsonUtil() {
    // Private constructor to hide implicit one
  }

  /**
   * Transform object in String
   * @param objectToSerialize object to serialize
   * @return String built
   */
  public static String serialize(Object objectToSerialize) {
    String objectSerialized = null;
    try {
      objectSerialized = new ObjectMapper().writeValueAsString(objectToSerialize);
    } catch (JsonProcessingException e) {
      log.error("Issue when serializing:%s".formatted(e.getMessage()));
    }
    return objectSerialized;
  }
}
