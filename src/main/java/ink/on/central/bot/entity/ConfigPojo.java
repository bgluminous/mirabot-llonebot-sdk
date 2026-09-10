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
  /**
   * 连接模式，缺省 forward
   * <p>forward：插件主动连接 LLOneBot 正向 WebSocket
   * <p>reverse：插件作为服务端，等待 LLOneBot 反向连入
   */
  private String mode = "forward";
  /** URL（正向为 LLOneBot 地址，反向为本地监听地址，如 ws://0.0.0.0:8765） */
  private String url;
  /** Token */
  private String token;
  /** 响应清理间隔 */
  private Integer resCleanInterval = 60;

  /** 自定义配置项 */
  private Map<String, String> custom;
}
