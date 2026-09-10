package ink.on.central.bot.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;

/**
 * Jackson封装工具类
 *
 * @author BGLuminous
 * @version 1.1.0-20250916
 * @since 1.1.0-20250916
 */
public class MiraBotJsonUtil {
  private static final ObjectMapper objectMapper = JsonMapper.builder()
    .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
    .changeDefaultPropertyInclusion(
      incl -> incl.withValueInclusion(JsonInclude.Include.NON_NULL)
    )
    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    .build();

  /** 将对象转换为JSON字符串 */
  public static String toJson(Object obj) {
    return objectMapper.writeValueAsString(obj);
  }

  /** 将对象转换为JSON字符串，并格式化 */
  public static String toJsonPretty(Object obj) {
    return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
  }

  /** 将JSON字符串转换为指定类型的对象 */
  public static <T> T fromJson(String json, Class<T> clazz) {
    return objectMapper.readValue(json, clazz);
  }

  /** 将JSON字符串转换为指定类型的复杂对象（如List、Map等） */
  public static <T> T fromJson(String json, TypeReference<T> type) {
    return objectMapper.readValue(json, type);
  }

  public static <T> T fromJson(InputStream is, Class<T> configPojoClass) throws IOException {
    return objectMapper.readValue(is, configPojoClass);
  }

  public static JsonNode readTree(String dataJson) {
    return objectMapper.readTree(dataJson);
  }

  public static <T> T treeToValue(JsonNode dataJson, Class<T> clazz) {
    return objectMapper.treeToValue(dataJson, clazz);
  }

  public static <T> T treeToValue(JsonNode dataJson, TypeReference<T> type) {
    return objectMapper.treeToValue(dataJson, type);
  }
}
