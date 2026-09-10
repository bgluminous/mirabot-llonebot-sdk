package ink.on.central.bot.manager;

import ink.on.central.bot.entity.type.MiraBotInternalType;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.*;

/**
 * MiraBot线程管理器
 *
 * @author BGLuminous
 * @version 1.3.0-20260910
 * @since 1.0.0-20250519
 */
@Slf4j
@SuppressWarnings("resource")
public class MiraBotThreadManager {
  /** K/V线程Map */
  private final ConcurrentHashMap<String, ThreadPoolExecutor> executorMap = new ConcurrentHashMap<>();

  /** 是否初始化 */
  private volatile boolean initialized = false;
  /** 是否已关闭 */
  private volatile boolean shutdown = false;

  /** 使用静态内部类 Holder 实现懒加载单例 */
  private static final class Holder {
    private static final MiraBotThreadManager INSTANCE = new MiraBotThreadManager();
  }

  /** 私有构造 */
  private MiraBotThreadManager() {
  }

  /** 获取单例 */
  public static MiraBotThreadManager getInstance() {
    return Holder.INSTANCE;
  }

  /** 初始化 */
  public static void init() {
    log.info("正在初始化线程池管理器...");
    MiraBotThreadManager instance = getInstance();
    if (!instance.initialized) {
      synchronized (MiraBotThreadManager.class) {
        if (!instance.initialized) {
          instance.initialized = true;
          initDefault(instance);
        }
      }
    }
  }

  /** 初始化默认线程 */
  private static void initDefault(@NotNull MiraBotThreadManager instance) {
    instance.executorMap.computeIfAbsent(
      MiraBotInternalType.Thread.DEFAULT.toString(),
      key -> {
        log.info("正在初始化默认线程池...");
        return new ThreadPoolExecutor(
          2,
          4,
          60,
          TimeUnit.SECONDS,
          new LinkedBlockingQueue<>(100),
          new MiraBotThreadFactory("MiraBot-Default"),
          new LoggingCallerRunsPolicy()
        );
      }
    );
    instance.executorMap.computeIfAbsent(
      MiraBotInternalType.Thread.BLOCKING.toString(),
      key -> {
        log.info("正在初始化阻塞线程池...");
        return new ThreadPoolExecutor(
          1,
          1,
          60,
          TimeUnit.SECONDS,
          new LinkedBlockingQueue<>(100),
          new MiraBotThreadFactory("MiraBot-Block"),
          new LoggingCallerRunsPolicy()
        );
      }
    );
  }

  /**
   * 创建特殊阻塞线程池
   *
   * @param clzName 类名
   */
  @NotNull
  private ThreadPoolExecutor createSpecialBlockingThreadPool(@NotNull String clzName) {
    int queueSize = "SocketClient".equals(clzName) ? 1024 : 100;
    return new ThreadPoolExecutor(
      1,
      1,
      60,
      TimeUnit.SECONDS,
      new LinkedBlockingQueue<>(queueSize),
      new MiraBotThreadFactory("MiraBot-Block-" + clzName),
      new LoggingCallerRunsPolicy()
    );
  }

  /**
   * 推送线程
   *
   * @param threadKey 线程标识
   * @param type      线程类型
   * @param runnable  线程任务
   */
  public static void push(String threadKey, MiraBotInternalType.Thread type, Runnable runnable) {
    MiraBotThreadManager instance = getInstance();
    String key = type == MiraBotInternalType.Thread.BLOCKING_SPECIAL ? threadKey : type.name();
    Executor currentExecutor = instance.executorMap.computeIfAbsent(
      key, instance::createSpecialBlockingThreadPool
    );
    currentExecutor.execute(runnable);
  }

  /**
   * 销毁线程池
   *
   * @param threadKey 线程标识
   */
  public static void destroy(String threadKey) {
    MiraBotThreadManager instance = getInstance();
    ThreadPoolExecutor executor = instance.executorMap.get(threadKey);
    if (executor != null) {
      try {
        executor.shutdown();
        if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
          executor.shutdownNow();
        }
      } catch (InterruptedException e) {
        executor.shutdownNow();
        Thread.currentThread().interrupt();
      } finally {
        instance.executorMap.remove(threadKey);
      }
    }
  }

  /** 关闭所有线程池 */
  public void shutdown() {
    log.info("开始关闭所有线程池...");
    if (this.shutdown) return;
    synchronized (MiraBotThreadManager.class) {
      if (this.shutdown) return;
      for (ExecutorService executor : this.executorMap.values()) {
        executor.shutdown();
      }
      this.shutdown = true;
    }
  }

  /** 队列满时打日志，再由调用线程执行，避免静默丢任务 */
  private static final class LoggingCallerRunsPolicy implements RejectedExecutionHandler {
    private final ThreadPoolExecutor.CallerRunsPolicy delegate =
      new ThreadPoolExecutor.CallerRunsPolicy();

    @Override
    public void rejectedExecution(Runnable runnable, ThreadPoolExecutor executor) {
      log.warn("线程池队列已满，改为调用线程执行: {}", executor);
      this.delegate.rejectedExecution(runnable, executor);
    }
  }

}
