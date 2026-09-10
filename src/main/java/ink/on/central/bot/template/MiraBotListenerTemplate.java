package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.LLOBEventRoot;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * MiraBot Listener模板
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public abstract class MiraBotListenerTemplate<T extends LLOBEventRoot> {
  /** 事件ID */
  @Getter
  private final LLOBEventType eventId;
  /** 事件数据 */
  protected final T data;
  /** 接收时间 */
  protected final Long receivedTime;
  /** 临时存储 */
  @SuppressWarnings("unused")
  protected final Map<String, Object> store = new HashMap<>();

  /** 获取事件 ID */
  protected abstract LLOBEventType setEventId();

  /** 构造函数 */
  public MiraBotListenerTemplate(T data, Long receivedTime) {
    this.eventId = setEventId();
    this.data = data;
    this.receivedTime = receivedTime;
  }

  /** 入口 */
  public final void entrance() {
    try {
      if (validator()) {
        process();
      }
    } catch (Exception ex) {
      try {
        errorHandler(ex);
      } catch (Exception ex1) {
        LoggerFactory
          .getLogger(getClass())
          .error("{}监听器的ErrorHandler出现异常! 错误信息: {}", getClass().getSimpleName(), ex1.getMessage());
      }
    }
  }

  /** 验证 */
  public abstract boolean validator() throws Exception;

  /** 处理 */
  public abstract void process() throws Exception;

  /** 错误处理 */
  @SuppressWarnings("all")
  public void errorHandler(@NotNull Exception ex) throws Exception {
    ex.printStackTrace();
  }

}
