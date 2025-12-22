package ink.on.central.bot.template;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * MiraBot Scheduler模板
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public abstract class MiraBotSchedulerTemplate implements Job {
  /** Scheduler ID */
  @Getter
  private final String eventId;
  /** 临时存储 */
  @SuppressWarnings("unused")
  protected final Map<String, Object> store = new HashMap<>();

  /** 构造函数 */
  protected MiraBotSchedulerTemplate() {
    this.eventId = setEventId();
  }

  /** 获取事件ID */
  protected String setEventId() {
    return getClass().getSimpleName();
  }

  @Override
  public final void execute(JobExecutionContext jobExecutionContext) {
    try {
      process();
    } catch (Exception ex) {
      try {
        errorHandler(ex);
      } catch (Exception ex1) {
        LoggerFactory
          .getLogger(getClass())
          .error("%s定时器的ErrorHandler出现异常! 错误信息: {}", ex1.getMessage());
      }
    }
  }

  /** 处理 */
  public abstract void process() throws Exception;

  /** 错误处理 */
  @SuppressWarnings("all")
  public void errorHandler(@NotNull Exception ex) {
    ex.printStackTrace();
  }

}
