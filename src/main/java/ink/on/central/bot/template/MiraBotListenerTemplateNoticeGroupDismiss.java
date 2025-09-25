package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.notice.LLOBEventNoticeGroupDismiss;

/**
 * MiraBot 群解散事件监听器模板
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public abstract class MiraBotListenerTemplateNoticeGroupDismiss
  extends MiraBotListenerTemplate<LLOBEventNoticeGroupDismiss> {

  /** 构造函数 */
  public MiraBotListenerTemplateNoticeGroupDismiss(
    LLOBEventNoticeGroupDismiss data, Long receivedTime
  ) {
    super(data, receivedTime);
  }

  /** 获取事件ID */
  @Override
  protected final LLOBEventType setEventId() {
    return LLOBEventType.NOTICE_GROUP_DISMISS;
  }

}
