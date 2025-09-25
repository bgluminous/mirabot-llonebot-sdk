package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.notice.LLOBEventNoticeFriendAdd;

/**
 * MiraBot 好友添加事件监听器模板
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public abstract class MiraBotListenerTemplateNoticeFriendAdd
  extends MiraBotListenerTemplate<LLOBEventNoticeFriendAdd> {

  /** 构造函数 */
  public MiraBotListenerTemplateNoticeFriendAdd(LLOBEventNoticeFriendAdd data, Long receivedTime) {
    super(data, receivedTime);
  }

  /** 获取事件ID */
  @Override
  protected final LLOBEventType setEventId() {
    return LLOBEventType.NOTICE_FRIEND_ADD;
  }

}
