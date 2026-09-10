package ink.on.central.bot.manager;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.ConfigPojo;
import ink.on.central.bot.entity.event.LLOBEventRoot;
import ink.on.central.bot.entity.type.MiraBotInternalType;
import ink.on.central.bot.exception.MiraBotError;
import ink.on.central.bot.exception.MiraBotRuntimeException;
import ink.on.central.bot.utils.MiraBotJsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.java_websocket.WebSocket;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.handshake.ServerHandshake;
import org.java_websocket.server.WebSocketServer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import tools.jackson.databind.JsonNode;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Deque;
import java.util.Iterator;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * MiraBot LLOneBot Socket 管理类
 *
 * @author BGLuminous
 * @version 1.3.0-20260910
 * @since 1.0.0-20250916
 */
@Slf4j
public class MiraBotSocketManager {
  /** 正向客户端 */
  private BotSocketClient client = null;
  /** 反向服务端 */
  private BotSocketServer server = null;
  /** 反向已连接的 LLOneBot 客户端，队尾为最近连入 */
  private final Deque<WebSocket> reverseClients = new ConcurrentLinkedDeque<>();
  /** 主动关闭标记，避免 shutdown 触发重连 */
  private volatile boolean shutdownFlag = false;
  /** 正向重连中 */
  private final AtomicBoolean reconnecting = new AtomicBoolean(false);
  /** 正向连续重连次数 */
  private volatile int reconnectAttempt = 0;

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

  /**
   * 发送 API 请求 JSON
   * <p>正向发给当前连接；反向发给最近一条仍打开的 LLOneBot 连接
   *
   * @param dataJsonStr 请求 JSON
   */
  public static void send(String dataJsonStr) {
    Holder.INSTANCE.internalSend(dataJsonStr);
  }

  /** 初始化 */
  public void internalInit() {
    log.info("正在初始化Socket连接管理器...");
    this.shutdownFlag = false;
    ConfigPojo config = MiraBotConfigManager.getConfig();
    String mode = config.getMode();
    if (mode == null || mode.isBlank() || "forward".equalsIgnoreCase(mode)) {
      connectForward(config);
      return;
    }
    if ("reverse".equalsIgnoreCase(mode)) {
      listenReverse(config);
      return;
    }
    throw new MiraBotError("未知的Socket模式: " + mode);
  }

  /** 正向：插件主动连接 LLOneBot */
  private void connectForward(@NotNull ConfigPojo config) {
    if (this.shutdownFlag) {
      return;
    }
    String url = config.getUrl();
    if (url == null || url.isBlank()) {
      throw new MiraBotError("正向模式必须配置 url，例如 ws://127.0.0.1:3001");
    }
    URI uri;
    try {
      uri = URI.create(url);
    } catch (IllegalArgumentException ex) {
      throw new MiraBotError("正向模式 url 无法解析: " + url);
    }
    if (uri.getScheme() == null || uri.getHost() == null) {
      throw new MiraBotError("正向模式 url 无法解析: " + url);
    }
    log.info("正向连接: {} Token[{}]", url, maskToken(config.getToken()));
    BotSocketClient newClient = new BotSocketClient(uri);
    if (config.getToken() != null && !config.getToken().isEmpty()) {
      newClient.addHeader("Authorization", "Bearer %s".formatted(config.getToken()));
    }
    BotSocketClient previous = this.client;
    this.client = newClient;
    if (previous != null && previous != newClient) {
      try {
        previous.close();
      } catch (Exception ex) {
        log.debug("关闭旧正向连接: {}", ex.getMessage());
      }
    }
    newClient.connect();
  }

  /** 反向：插件作为服务端，等待 LLOneBot 连入 */
  private void listenReverse(@NotNull ConfigPojo config) {
    String url = config.getUrl();
    if (url == null || url.isBlank()) {
      throw new MiraBotError("反向模式必须配置 url，例如 ws://0.0.0.0:8765");
    }
    URI uri;
    try {
      uri = URI.create(url);
    } catch (IllegalArgumentException ex) {
      throw new MiraBotError("反向模式 url 无法解析: " + url);
    }
    String host = uri.getHost();
    int port = uri.getPort();
    if (host == null || host.isEmpty() || port < 0) {
      throw new MiraBotError("反向模式 url 必须包含 host 和 port，例如 ws://0.0.0.0:8765");
    }
    log.info("反向监听: {} Token[{}]", url, maskToken(config.getToken()));
    this.server = new BotSocketServer(new InetSocketAddress(host, port), config.getToken());
    this.server.start();
  }

  /** 正向断线后指数退避重连，上限 30s */
  private void scheduleForwardReconnect() {
    if (this.shutdownFlag) {
      return;
    }
    if (!this.reconnecting.compareAndSet(false, true)) {
      return;
    }
    long delay = Math.min(30_000L, 1000L * (1L << Math.min(this.reconnectAttempt, 5)));
    this.reconnectAttempt++;
    log.warn("正向连接已断开，{}ms 后尝试第 {} 次重连", delay, this.reconnectAttempt);
    MiraBotThreadManager.push(
      "SocketReconnect",
      MiraBotInternalType.Thread.BLOCKING_SPECIAL,
      () -> {
        boolean retry = false;
        try {
          long remaining = delay;
          while (remaining > 0 && !this.shutdownFlag) {
            long slice = Math.min(500L, remaining);
            Thread.sleep(slice);
            remaining -= slice;
          }
          if (this.shutdownFlag) {
            return;
          }
          log.info("正在正向重连 LLOneBot...");
          connectForward(MiraBotConfigManager.getConfig());
        } catch (InterruptedException ex) {
          Thread.currentThread().interrupt();
        } catch (Exception ex) {
          log.warn("正向重连失败: {}", ex.getMessage());
          retry = !this.shutdownFlag;
        } finally {
          this.reconnecting.set(false);
        }
        if (retry) {
          scheduleForwardReconnect();
        }
      }
    );
  }

  /** 发送 */
  private void internalSend(String dataJsonStr) {
    if (this.server != null) {
      WebSocket target = latestOpenReverseClient();
      if (target == null) {
        throw new MiraBotRuntimeException("Bot实例不存在!");
      }
      target.send(dataJsonStr);
      return;
    }
    if (this.client == null || !this.client.isOpen()) {
      throw new MiraBotRuntimeException("Bot实例不存在!");
    }
    this.client.send(dataJsonStr);
  }

  @Nullable
  private WebSocket latestOpenReverseClient() {
    Iterator<WebSocket> iterator = this.reverseClients.descendingIterator();
    while (iterator.hasNext()) {
      WebSocket ws = iterator.next();
      if (ws != null && ws.isOpen()) {
        return ws;
      }
    }
    return null;
  }

  private static String maskToken(String token) {
    if (token == null || token.isEmpty()) {
      return "(empty)";
    }
    return token.replaceAll("^(...).*(.)$", "$1*******");
  }

  /** 处理事件 */
  private void processEvent(String dataJson, long receivedTime) {
    try {
      JsonNode node = MiraBotJsonUtil.readTree(dataJson);
      if (node.get("retcode") != null) { // API返回
        log.debug("接收API返回:{}", dataJson);
        JsonNode echoNode = node.get("echo");
        String echo = echoNode == null || echoNode.isNull() ? null : echoNode.asString();
        JsonNode dataNode = node.get("data");
        if (echo != null) {
          MiraBotResponseManager.push(echo, dataJson, dataNode);
        }
        if ("ok".equals(node.get("status") == null ? null : node.get("status").asString())) {
          MiraBotHookManager.fireResponse(echo, dataJson, dataNode);
        } else {
          String message = node.get("message") == null || node.get("message").isNull()
            ? null
            : node.get("message").asString();
          log.error("API返回错误! 错误信息: {}", message);
          MiraBotHookManager.fireResponseError(echo, dataJson, message);
        }
        return;
      }
      // 上报事件
      LLOBEventType eventType = LLOBEventType.analyze(node);
      Class<?> entityClass = eventType.getEventEntityClass();
      if (eventType == LLOBEventType.RAW
        || entityClass == null
        || !LLOBEventRoot.class.isAssignableFrom(entityClass)) {
        log.warn("未知事件，已忽略: {}", dataJson);
        return;
      }
      log.debug(
        "接收事件: {} 目标实体类: {} 详细信息: {}",
        eventType.name(), entityClass.getName(), dataJson
      );
      Object objectEntity = MiraBotJsonUtil.fromJson(dataJson, entityClass);
      MiraBotListenerManager.getInstance().push(eventType, objectEntity, receivedTime);
    } catch (Exception ex) {
      log.error("Json解析错误! 错误信息: {}", ex.getMessage());
    }
  }

  public void shutdown() {
    log.info("开始关闭Socket连接...");
    this.shutdownFlag = true;
    if (this.client != null) {
      this.client.close();
    }
    if (this.server != null) {
      try {
        this.server.stop();
      } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
        log.warn("关闭反向Socket服务被中断: {}", ex.getMessage());
      }
    }
    this.reverseClients.clear();
  }

  /** 正向 Bot Socket 客户端 */
  public class BotSocketClient extends WebSocketClient {
    /** 构造函数 */
    public BotSocketClient(URI serverUri) {
      super(serverUri);
    }

    /** 打开连接 */
    @Override
    public void onOpen(ServerHandshake handshake) {
      log.info("开始连接LLOneBot Socket服务器！");
      MiraBotSocketManager.this.reconnectAttempt = 0;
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
      if (MiraBotSocketManager.this.shutdownFlag) {
        return;
      }
      if (MiraBotSocketManager.this.client != this) {
        return;
      }
      MiraBotSocketManager.this.scheduleForwardReconnect();
    }

    /** 错误处理 */
    @Override
    public void onError(@NotNull Exception ex) {
      log.warn("Socket处理过程出错! 错误信息:{}", ex.getMessage());
    }

  }

  /** 反向 Bot Socket 服务端 */
  public class BotSocketServer extends WebSocketServer {
    /** 期望的 Token，空则不校验 */
    private final String expectedToken;

    public BotSocketServer(InetSocketAddress address, String expectedToken) {
      super(address);
      this.expectedToken = expectedToken;
    }

    @Override
    public void onStart() {
      log.info("反向 WebSocket 已启动，等待 LLOneBot 连入...");
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
      if (this.expectedToken != null && !this.expectedToken.isEmpty()
        && !isAuthorized(handshake, this.expectedToken)) {
        log.warn("反向连接鉴权失败，已关闭");
        conn.close(1008, "Unauthorized");
        return;
      }
      MiraBotSocketManager.this.reverseClients.addLast(conn);
      log.info("LLOneBot 已连接 {}", conn.getRemoteSocketAddress());
    }

    @Override
    public void onMessage(WebSocket conn, String data) {
      long receivedTime = System.currentTimeMillis();
      MiraBotThreadManager.push(
        "SocketClient",
        MiraBotInternalType.Thread.BLOCKING_SPECIAL,
        () -> processEvent(data, receivedTime)
      );
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
      MiraBotSocketManager.this.reverseClients.remove(conn);
      log.warn(
        "反向客户端断开! code:{} reason:{} 来源:{}",
        code, reason, remote ? "远程主机" : "本机"
      );
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
      log.warn("反向Socket处理过程出错! 错误信息:{}", ex.getMessage());
    }
  }

  private static boolean isAuthorized(ClientHandshake handshake, String expectedToken) {
    String expected = "Bearer %s".formatted(expectedToken);
    String auth = handshake.getFieldValue("Authorization");
    if (expected.equals(auth)) {
      return true;
    }
    String accessToken = queryParam(handshake.getResourceDescriptor(), "access_token");
    return expectedToken.equals(accessToken);
  }

  @Nullable
  private static String queryParam(String resource, String name) {
    if (resource == null) {
      return null;
    }
    int queryIndex = resource.indexOf('?');
    if (queryIndex < 0 || queryIndex >= resource.length() - 1) {
      return null;
    }
    String query = resource.substring(queryIndex + 1);
    for (String pair : query.split("&")) {
      int eq = pair.indexOf('=');
      if (eq <= 0) {
        continue;
      }
      if (name.equals(pair.substring(0, eq))) {
        return URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
      }
    }
    return null;
  }

}
