package ink.on.central.bot.template;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.quartz.Job;
import org.quartz.JobExecutionContext;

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
  public void execute(JobExecutionContext jobExecutionContext) {
    try {
      process();
    } catch (Exception ex) {
      errorHandler(ex);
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
