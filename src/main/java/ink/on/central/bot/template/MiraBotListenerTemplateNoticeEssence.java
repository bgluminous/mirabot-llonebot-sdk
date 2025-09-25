package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.notice.LLOBEventNoticeEssence;

/**
 * MiraBot 群精华事件监听器模板
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public abstract class MiraBotListenerTemplateNoticeEssence
  extends MiraBotListenerTemplate<LLOBEventNoticeEssence> {

  /** 构造函数 */
  public MiraBotListenerTemplateNoticeEssence(LLOBEventNoticeEssence data, Long receivedTime) {
    super(data, receivedTime);
  }

  /** 获取事件ID */
  @Override
  protected final LLOBEventType setEventId() {
    return LLOBEventType.NOTICE_ESSENCE;
  }

}
