package ink.on.central.bot.entity.type;

/**
 * MiraBot内部枚举类
 *
 * @author BGLuminous
 * @version 1.0.0-20250919
 * @since 1.0.0-20250919
 */
public enum MiraBotInternalType {
  ;

  /** 线程 */
  public enum Thread {
    /** 阻塞线程(队列线程池) */
    BLOCKING,
    /** 专用阻塞线程(专有阻塞线程池) */
    BLOCKING_SPECIAL,
    /** 默认线程(共用线程池) */
    DEFAULT
  }

  /** 配置项 */
  public enum Config {
    /** 额外的监听器包位置 */
    EXTRA_LISTENER_PACKAGE,
    /** 额外的定时器包位置 */
    EXTRA_SCHEDULER_PACKAGE,
    /** 额外的钩子包位置 */
    EXTRA_HOOK_PACKAGE,
  }

}
