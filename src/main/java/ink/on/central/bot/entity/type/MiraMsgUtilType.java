package ink.on.central.bot.entity.type;

/**
 * MiraBot工具类枚举
 *
 * @author BGLuminous
 * @version 1.0.0-20250523
 * @since 1.0.0-20250523
 */
public enum MiraMsgUtilType {
  ;

  /** 文本匹配方式 */
  public enum TextEquals {
    /** 完全匹配 */
    FULL,
    /** 正则匹配 */
    REGEX_FULL,
    /** 正则匹配 Find模式 */
    REGEX_FIND,
    /** 包含 */
    CONTAINS,
    /** 前缀匹配 */
    STARTS_WITH
  }

}
