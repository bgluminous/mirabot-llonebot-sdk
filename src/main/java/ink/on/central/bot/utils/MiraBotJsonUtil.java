package ink.on.central.bot.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;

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
  private static final ObjectMapper objectMapper = new ObjectMapper();

  static {
    // 配置ObjectMapper以满足通用需求
    // 驼峰转下划线
    objectMapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
    // 不序列化NULL
    objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    // 忽略不存在的参数
    objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
  }

  /** 将对象转换为JSON字符串 */
  public static String toJson(Object obj) throws JsonProcessingException {
    return objectMapper.writeValueAsString(obj);
  }

  /** 将对象转换为JSON字符串，并格式化 */
  public static String toJsonPretty(Object obj) throws JsonProcessingException {
    return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
  }

  /** 将JSON字符串转换为指定类型的对象 */
  public static <T> T fromJson(String json, Class<T> clazz) throws JsonProcessingException {
    return objectMapper.readValue(json, clazz);
  }

  /** 将JSON字符串转换为指定类型的复杂对象（如List、Map等） */
  public static <T> T fromJson(String json, TypeReference<T> type) throws JsonProcessingException {
    return objectMapper.readValue(json, type);
  }

  public static <T> T fromJson(InputStream is, Class<T> configPojoClass) throws IOException {
    return objectMapper.readValue(is, configPojoClass);
  }

  public static JsonNode readTree(String dataJson) throws JsonProcessingException {
    return objectMapper.readTree(dataJson);
  }

  public static <T> T treeToValue(JsonNode dataJson, Class<T> clazz)
    throws JsonProcessingException {
    return objectMapper.treeToValue(dataJson, clazz);
  }
}
