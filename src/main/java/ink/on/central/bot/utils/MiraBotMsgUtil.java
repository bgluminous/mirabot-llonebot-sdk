package ink.on.central.bot.utils;

import ink.on.central.bot.entity.request.msg.part.*;
import ink.on.central.bot.entity.request.msg.part.hal.LLOBMsgPart;
import ink.on.central.bot.entity.type.MiraMsgUtilType;
import ink.on.central.bot.exception.MiraBotException;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Mira 消息工具
 *
 * @author BGLuminous
 * @version 1.2.0-20251222
 * @since 1.1.0-20250918
 */
@Slf4j
public class MiraBotMsgUtil {

  /** 构造器 */
  public MiraBotMsgUtil() {
  }

  /**
   * 将消息数据转换为消息对象
   *
   * @param messageData 消息数据
   *
   * @return 消息对象
   */
  public static List<LLOBMsgPart> toMessageMap(@NotNull List<Map<String, Object>> messageData) {
    MiraBotMsgBuilder builder = new MiraBotMsgBuilder();
    for (Map<String, Object> messageDatum : messageData) {
      LLOBMsgPart messagePart = fromMessage(messageDatum);
      if (messagePart != null) {
        builder.merge(messagePart);
      }
    }
    return builder.build();
  }

  /**
   * 将消息对象转换为标准的消息片段
   *
   * @param messageMap 消息对象
   *
   * @return 消息片段
   */
  private static LLOBMsgPart fromMessage(@NotNull Map<String, Object> messageMap) {
    Object type = messageMap.get("type");
    @SuppressWarnings("unchecked")
    Map<String, String> dataMap = (Map<String, String>) messageMap.get("data");
    return switch (type.toString()) {
      case "at" -> new LLOBMsgAt(dataMap.get("qqid"));
      case "dice" -> new LLOBMsgDice(Integer.valueOf(dataMap.get("result")));
      case "face" -> new LLOBMsgFace(Integer.valueOf(dataMap.get("id")));
      case "forward" -> new LLOBMsgForward(dataMap.get("id"));
      case "image" -> new LLOBMsgImage(dataMap.get("file"), dataMap.get("url"));
      case "json" -> new LLOBMsgJsonCard(dataMap.get("data"));
      case "record" -> new LLOBMsgRecord(dataMap.get("file"));
      case "reply" -> new LLOBMsgReply(Long.valueOf(dataMap.get("id")));
      case "rps" -> new LLOBMsgRps();
      case "text" -> new LLOBMsgText(dataMap.get("text"));
      case "video" -> new LLOBMsgVideo(dataMap.get("file"));
      default -> getDefault(type.toString());
    };
  }

  @Nullable
  private static LLOBMsgPart getDefault(@NotNull String type) {
    if (type.equals("music") || type.equals("musicCustom") || type.equals("node")) {
      log.warn("懒得支持的消息类型: {}", type);
    } else {
      log.warn("未知消息类型: {}", type);
    }
    return null;
  }

  /**
   * 判断消息列表是否为纯文本消息
   *
   * @param msgList 消息列表
   *
   * @return 是否为纯文本消息
   */
  public static boolean isPureTextMessage(@NotNull List<Map<String, Object>> msgList) {
    for (Map<String, Object> msgMap : msgList) {
      if (!"text".equals(msgMap.get("type").toString())) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断消息列表中是否包含指定用户ID的@消息
   *
   * @param userId  用户ID
   * @param msgList 消息列表
   *
   * @return 是否包含指定用户ID的@消息
   */
  public static boolean containsAt(Long userId, @NotNull List<Map<String, Object>> msgList) {
    for (Map<String, Object> msgMap : msgList) {
      if (msgMap.get("type").equals("at")) {
        LLOBMsgPart atPart = fromMessage(msgMap);
        if (atPart instanceof LLOBMsgAt at) {
          if (Objects.equals(at.getData().getQq(), String.valueOf(userId))) {
            return true;
          }
        }
      }
    }
    return false;
  }

  /**
   * 提取纯文本消息
   *
   * @param msgList         消息列表
   * @param enablePureCheck 是否启用纯文本检查
   *
   * @return 纯文本消息
   */
  @NotNull
  public static String extractTextMessage(
    @NotNull List<Map<String, Object>> msgList, boolean enablePureCheck
  ) throws MiraBotException {
    StringBuilder sb = new StringBuilder();
    for (Map<String, Object> msgMap : msgList) {
      if (msgMap.get("type").equals("text")) {
        LLOBMsgPart textPart = fromMessage(msgMap);
        if (textPart instanceof LLOBMsgText text) {
          sb.append(text.getData().getText());
        }
      } else {
        if (enablePureCheck) {
          throw new MiraBotException("纯文本消息列表中存在非纯文本消息");
        }
      }
    }
    return sb.toString();
  }

  /**
   * 判断消息列表是否为纯文本消息并判断是否等于指定文本
   *
   * @param expectedOrRegex 纯文本消息或正则表达式
   * @param mode            判断模式
   * @param msgList         消息列表
   *
   * @return 是否为纯文本消息并判断是否等于指定文本
   */
  public static boolean textEquals(
    String expectedOrRegex,
    MiraMsgUtilType.TextEquals mode,
    List<Map<String, Object>> msgList
  ) throws MiraBotException {
    if (mode == null) {
      throw new MiraBotException("请指定判断模式");
    }
    if (msgList == null || msgList.isEmpty()) {
      return false;
    }
    try {
      String textMsg = extractTextMessage(msgList, true);
      if (mode == MiraMsgUtilType.TextEquals.CONTAINS) {
        return textMsg.contains(expectedOrRegex);
      } else if (mode == MiraMsgUtilType.TextEquals.FULL) {
        return textMsg.equals(expectedOrRegex);
      } else if (mode == MiraMsgUtilType.TextEquals.REGEX_FULL) {
        return textMsg.matches(expectedOrRegex);
      } else if (mode == MiraMsgUtilType.TextEquals.REGEX_FIND) {
        Pattern pattern = Pattern.compile(expectedOrRegex);
        return pattern.matcher(textMsg).find();
      } else if (mode == MiraMsgUtilType.TextEquals.STARTS_WITH) {
        return textMsg.startsWith(expectedOrRegex);
      }
    } catch (Exception ignored) {
    }
    return false;
  }


}
