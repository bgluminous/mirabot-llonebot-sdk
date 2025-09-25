package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.meta.LLOBEventMetaLifeCycle;

/**
 * MiraBot 生命周期监听器模板
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public abstract class MiraBotListenerTemplateMetaLifeCycle
  extends MiraBotListenerTemplate<LLOBEventMetaLifeCycle> {

  /** 构造函数 */
  public MiraBotListenerTemplateMetaLifeCycle(
    LLOBEventMetaLifeCycle data, Long receivedTime
  ) {
    super(data, receivedTime);
  }

  /** 获取事件ID */
  @Override
  protected final LLOBEventType setEventId() {
    return LLOBEventType.META_EVENT_LIFECYCLE;
  }

}
