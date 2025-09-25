package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.notice.LLOBEventNoticeGroupAdmin;

/**
 * MiraBot 群管理员事件监听器模板
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public abstract class MiraBotListenerTemplateNoticeGroupAdmin
  extends MiraBotListenerTemplate<LLOBEventNoticeGroupAdmin> {

  /** 构造函数 */
  public MiraBotListenerTemplateNoticeGroupAdmin(
    LLOBEventNoticeGroupAdmin data, Long receivedTime
  ) {
    super(data, receivedTime);
  }

  /** 获取事件ID */
  @Override
  protected final LLOBEventType setEventId() {
    return LLOBEventType.NOTICE_GROUP_ADMIN;
  }

}
