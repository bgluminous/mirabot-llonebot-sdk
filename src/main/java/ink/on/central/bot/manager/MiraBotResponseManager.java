package ink.on.central.bot.manager;

import com.fasterxml.jackson.databind.JsonNode;
import ink.on.central.bot.entity.ConfigPojo;
import ink.on.central.bot.entity.response.LLOBResWrapper;
import ink.on.central.bot.entity.type.MiraBotInternalType;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * MiraBot响应管理器
 *
 * @author BGLuminous
 * @version 1.0.0-20250925
 * @since 1.0.0-20250925
 */
@Slf4j
public class MiraBotResponseManager {
  /** 响应缓冲区 */
  private final Map<String, LLOBResWrapper> resposeBufMap = new HashMap<>();
  /** 关闭Flag */
  private Boolean shutdownFlag = false;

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
  @SuppressWarnings({ "BusyWait" })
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
        }
        if (Holder.INSTANCE.resposeBufMap.isEmpty()) {
          log.info("API返回管理器垃圾回收触发~ 当前缓存Map为空，正在跳过......");
          continue;
        }
        log.info("API返回管理器垃圾回收触发~ 当前缓存Map大小: {}", Holder.INSTANCE.resposeBufMap.size());
        Iterator<String> keyIterator = Holder.INSTANCE.resposeBufMap.keySet().iterator();
        while (keyIterator.hasNext()) {
          String key = keyIterator.next();
          LLOBResWrapper responseManageWrap = Holder.INSTANCE.resposeBufMap.get(key);
          ConfigPojo configPojo = MiraBotConfigManager.getConfig();
          long timeOffset = System.currentTimeMillis() - responseManageWrap.getTimestamp();
          if (timeOffset > configPojo.getResCleanInterval() * 1000L) {
            log.debug("删除过期的API返回事件 ID:{} 数据:{}", key, responseManageWrap);
            keyIterator.remove();
          }
        }
        log.info("API返回管理器垃圾回收完成~ 当前缓存Map大小: {}", Holder.INSTANCE.resposeBufMap.size());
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
   * @param responseId  请求ID
   * @param rawJson     返回数据原始Json
   * @param dataJsonStr 返回数据Json
   */
  public static void push(String responseId, String rawJson, JsonNode dataJsonStr) {
    Holder.INSTANCE.resposeBufMap.put(
      responseId,
      new LLOBResWrapper()
        .setTimestamp(System.currentTimeMillis())
        .setRaw(rawJson)
        .setDataJson(dataJsonStr)
    );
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
  @SuppressWarnings("BusyWait")
  public static LLOBResWrapper asyncGetRaw(String requestId, long timeoutSec) {
    long endTime = System.currentTimeMillis() + (timeoutSec * 1000L);
    while (System.currentTimeMillis() < endTime) {
      if (Holder.INSTANCE.resposeBufMap.containsKey(requestId)) {
        LLOBResWrapper wrapper = Holder.INSTANCE.resposeBufMap.get(requestId);
        Holder.INSTANCE.resposeBufMap.remove(requestId);
        return wrapper;
      }
      try {
        Thread.sleep(500L);
      } catch (Exception ex) {
        log.error("获取异步API返回事件线程睡眠过程发生错误! 错误信息:{}", ex.getMessage());
        Thread.currentThread().interrupt();
      }
    }
    log.warn("未找到请求 {} 的返回数据, 可以尝试增加接收时间或者检查代码逻辑错误!", requestId);
    return null;
  }


}
