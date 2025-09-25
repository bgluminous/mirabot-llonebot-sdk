package ink.on.central.bot.manager;

import com.fasterxml.jackson.databind.JsonNode;
import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.ConfigPojo;
import ink.on.central.bot.entity.type.MiraBotInternalType;
import ink.on.central.bot.utils.MiraBotJsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.jetbrains.annotations.NotNull;

import java.net.URI;

/**
 * MiraBot LLOneBot Socket 管理类
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
@Slf4j
public class MiraBotSocketManager {
  /** 客户端 */
  private BotSocketClient client = null;

  /** 使用静态内部类 Holder 实现懒加载单例 */
  private static final class Holder {
    private static final MiraBotSocketManager INSTANCE = new MiraBotSocketManager();
  }

  /** 获取单例 */
  public static MiraBotSocketManager getInstance() {
    return Holder.INSTANCE;
  }

  /** 初始化 */
  public static void init() {
    Holder.INSTANCE.internalInit();
  }

  /** 初始化 */
  public void internalInit() {
    log.info("正在初始化Socket连接管理器...");
    ConfigPojo config = MiraBotConfigManager.getConfig();
    log.debug(
      "正在连接: {} Token[{}]",
      config.getUrl(), config.getToken().replaceAll("^(...).*(.)$", "$1*******")
    );
    this.client = new BotSocketClient(URI.create(config.getUrl()));
    // 注入 Token
    if (config.getToken() != null) {
      this.client.addHeader("Authorization", "Bearer %s".formatted(config.getToken()));
    }
    this.client.connect();
  }

  /** 处理事件 */
  private void processEvent(String dataJson, long receivedTime) {
    try {
      JsonNode node = MiraBotJsonUtil.readTree(dataJson);
      if (node.get("retcode") != null) { // API返回
        log.debug("接收API返回:{}", dataJson);
        if ("ok".equals(node.get("status").asText())) {
          JsonNode dataJsonStr = node.get("data") != null ? node.get("data") : null;
          MiraBotResponseManager.push(node.get("echo").asText(), dataJson, dataJsonStr);
        } else {
          log.error("API返回错误! 错误信息: {}", node.get("message").asText());
        }
        return;
      }
      // 上报事件
      LLOBEventType eventType = LLOBEventType.analyze(node);
      log.debug(
        "接收事件: {} 目标实体类: {} 详细信息: {}",
        eventType.name(), eventType.getEventEntityClass().getName(), dataJson
      );
      Object objectEntity = MiraBotJsonUtil.fromJson(dataJson, eventType.getEventEntityClass());
      MiraBotListenerManager.getInstance().push(eventType, objectEntity, receivedTime);
    } catch (Exception ex) {
      log.error("Json解析错误! 错误信息: {}", ex.getMessage());
    }
  }

  public void shutdown() {
    log.info("开始关闭Socket客户端连接...");
    if (this.client != null) {
      this.client.close();
    }
  }

  /** Bot Socket 客户端 */
  public class BotSocketClient extends WebSocketClient {
    /** 构造函数 */
    public BotSocketClient(URI serverUri) {
      super(serverUri);
    }

    /** 打开连接 */
    @Override
    public void onOpen(ServerHandshake handshake) {
      log.info("开始连接LLOneBot Socket服务器！");
      MiraBotGlobalValManager.push("SocketClient", this);
    }

    /** 收到消息 */
    @Override
    public void onMessage(String data) {
      long receivedTime = System.currentTimeMillis();
      MiraBotThreadManager.push(
        "SocketClient",
        MiraBotInternalType.Thread.BLOCKING_SPECIAL,
        () -> processEvent(data, receivedTime)
      );
    }

    /** 关闭连接 */
    @Override
    public void onClose(int code, String reason, boolean remote) {
      log.warn("连接关闭! code:{} reason:{} 来源:{}", code, reason, remote ? "远程主机" : "本机");
    }

    /** 错误处理 */
    @Override
    public void onError(@NotNull Exception ex) {
      log.warn("Socket处理过程出错! 错误信息:{}", ex.getMessage());
    }

  }

}
