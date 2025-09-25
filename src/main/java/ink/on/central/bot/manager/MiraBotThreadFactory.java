package ink.on.central.bot.manager;


import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/** 线程工厂 */
class MiraBotThreadFactory implements ThreadFactory {

  /** 线程名前缀 */
  public final String namePrefix;
  /** 当前线程组 */
  private final ThreadGroup threadGroup = Thread.currentThread().getThreadGroup();
  /** 当前线程编号 */
  private final AtomicInteger threadNumber = new AtomicInteger(1);

  /** 构造方法 */
  public MiraBotThreadFactory(String prefix) {
    namePrefix = String.format("%s-", prefix);
  }

  /**
   * 创建线程
   *
   * @param runnable a runnable to be executed by new thread instance
   *
   * @return Thread
   */
  @Override
  public Thread newThread(@NotNull Runnable runnable) {
    String threadName = namePrefix + threadNumber.getAndIncrement();
    Thread thread = new Thread(threadGroup, runnable, threadName, 0);
    if (thread.isDaemon()) {
      thread.setDaemon(false);
    }
    if (thread.getPriority() != Thread.NORM_PRIORITY) {
      thread.setPriority(Thread.NORM_PRIORITY);
    }
    return thread;
  }

}
