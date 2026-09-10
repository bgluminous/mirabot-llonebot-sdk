package ink.on.central.bot.manager;

import ink.on.central.bot.entity.ConfigPojo;
import ink.on.central.bot.entity.response.LLOBResWrapper;
import ink.on.central.bot.entity.type.MiraBotInternalType;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import tools.jackson.databind.JsonNode;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * MiraBot响应管理器
 *
 * @author BGLuminous
 * @version 1.3.0-20260910
 * @since 1.0.0-20250925
 */
@Slf4j
public class MiraBotResponseManager {
  /** 等待中的 API 返回 */
  private final ConcurrentHashMap<String, CompletableFuture<LLOBResWrapper>> pending =
    new ConcurrentHashMap<>();
  /** 关闭Flag */
  private volatile Boolean shutdownFlag = false;

  /** 使用静态内部类 Holder 实现懒加载单例 */
  private static final class Holder {
    private static final MiraBotResponseManager INSTANCE = new MiraBotResponseManager();
  }

  /** 获取单例 */
  public static MiraBotResponseManager getInstance() {
    return Holder.INSTANCE;
  }

  /** 初始化 */
  public static void init() {
    Holder.INSTANCE.internalInit();
  }

  /** 初始化 */
  private void internalInit() {
    String threadKey = MiraBotThreadManager.class.getSimpleName();
    MiraBotThreadManager.push(threadKey, MiraBotInternalType.Thread.BLOCKING_SPECIAL, () -> {
      while (true) {
        try {
          long totalTime = 60 * 1000L;
          while (totalTime > 0) {
            if (this.shutdownFlag) {
              return;
            }
            Thread.sleep(500);
            totalTime -= 500;
          }
        } catch (InterruptedException ex) {
          log.error("垃圾回收线程睡眠过程发生错误! 错误信息:{}", ex.getMessage());
          Thread.currentThread().interrupt();
          return;
        }
        if (this.shutdownFlag) {
          return;
        }
        if (Holder.INSTANCE.pending.isEmpty()) {
          log.debug("API返回管理器垃圾回收触发~ 当前缓存Map为空，正在跳过...");
          continue;
        }
        log.info("API返回管理器垃圾回收触发~ 当前缓存Map大小: {}", Holder.INSTANCE.pending.size());
        ConfigPojo configPojo = MiraBotConfigManager.getConfig();
        long expireMs = (configPojo.getResCleanInterval() == null
          ? 60 : configPojo.getResCleanInterval()) * 1000L;
        long now = System.currentTimeMillis();
        for (Map.Entry<String, CompletableFuture<LLOBResWrapper>> entry :
          Holder.INSTANCE.pending.entrySet()) {
          CompletableFuture<LLOBResWrapper> future = entry.getValue();
          if (future == null || !future.isDone()) {
            continue;
          }
          LLOBResWrapper wrapper = future.getNow(null);
          if (wrapper == null || wrapper.getTimestamp() == null
            || now - wrapper.getTimestamp() > expireMs) {
            Holder.INSTANCE.pending.remove(entry.getKey(), future);
          }
        }
        log.info("API返回管理器垃圾回收完成~ 当前缓存Map大小: {}", Holder.INSTANCE.pending.size());
      }
    });
  }

  public void shutdown() {
    log.info("开始关闭API返回管理器...");
    this.shutdownFlag = true;
    MiraBotThreadManager.destroy(MiraBotThreadManager.class.getSimpleName());
  }

  /**
   * 添加API返回事件
   *
   * @param responseId 请求ID
   * @param rawJson    返回数据原始Json
   * @param dataJson   返回数据Json
   */
  public static void push(String responseId, String rawJson, JsonNode dataJson) {
    LLOBResWrapper wrapper = new LLOBResWrapper()
      .setTimestamp(System.currentTimeMillis())
      .setRaw(rawJson)
      .setDataJson(dataJson);
    Holder.INSTANCE.pending.compute(responseId, (key, existing) -> {
      CompletableFuture<LLOBResWrapper> future =
        existing == null ? new CompletableFuture<>() : existing;
      future.complete(wrapper);
      return future;
    });
  }

  /**
   * 获取异步API返回事件
   *
   * @param requestId  请求ID
   * @param timeoutSec 超时时间
   *
   * @return 返回数据
   */
  @Nullable
  public static LLOBResWrapper asyncGetRaw(String requestId, long timeoutSec) {
    CompletableFuture<LLOBResWrapper> future = Holder.INSTANCE.pending.computeIfAbsent(
      requestId, key -> new CompletableFuture<>()
    );
    try {
      long timeout = Math.max(0L, timeoutSec);
      return future.get(timeout, TimeUnit.SECONDS);
    } catch (TimeoutException ex) {
      log.warn("未找到请求 {} 的返回数据, 可以尝试增加接收时间或者检查代码逻辑错误!", requestId);
      return null;
    } catch (InterruptedException ex) {
      log.error("获取异步API返回事件被中断! 错误信息:{}", ex.getMessage());
      Thread.currentThread().interrupt();
      return null;
    } catch (ExecutionException ex) {
      log.error("获取异步API返回事件失败! 错误信息:{}", ex.getMessage());
      return null;
    } finally {
      Holder.INSTANCE.pending.remove(requestId, future);
    }
  }

}
