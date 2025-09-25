package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.notice.LLOBEventNoticeProfileLike;

/**
 * MiraBot 名片点赞事件监听器模板
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public abstract class MiraBotListenerTemplateNoticeProfileLike
  extends MiraBotListenerTemplate<LLOBEventNoticeProfileLike> {

  /** 构造函数 */
  public MiraBotListenerTemplateNoticeProfileLike(
    LLOBEventNoticeProfileLike data, Long receivedTime
  ) {
    super(data, receivedTime);
  }

  /** 获取事件ID */
  @Override
  protected final LLOBEventType setEventId() {
    return LLOBEventType.NOTICE_PROFILE_LIKE;
  }

}
