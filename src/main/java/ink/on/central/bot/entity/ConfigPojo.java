package ink.on.central.bot.entity;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * Mira配置实体类
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
@Accessors(chain = true)
@Data
public class ConfigPojo {
  /** URL */
  private String url;
  /** Token */
  private String token;
  /** 响应清理间隔 */
  private Integer resCleanInterval = 60;

  /** 自定义配置项 */
  private Map<String, String> custom;
}
