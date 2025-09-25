package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.notice.LLOBEventNoticeGroupIncrease;

/**
 * MiraBot 群成员新增事件监听器模板
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public abstract class MiraBotListenerTemplateNoticeGroupIncrease
  extends MiraBotListenerTemplate<LLOBEventNoticeGroupIncrease> {

  /** 构造函数 */
  public MiraBotListenerTemplateNoticeGroupIncrease(
    LLOBEventNoticeGroupIncrease data, Long receivedTime
  ) {
    super(data, receivedTime);
  }

  /** 获取事件ID */
  @Override
  protected final LLOBEventType setEventId() {
    return LLOBEventType.NOTICE_GROUP_INCREASE;
  }

}
