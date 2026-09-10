package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.msg.LLOBEventPrivateMessage;

/**
 * MiraBot 机器人发出的私聊消息模板
 *
 * @author BGLuminous
 * @version 1.3.0-20260910
 * @since 1.3.0-20260910
 */
public abstract class MiraBotListenerTemplateMsgPrivateSent
  extends MiraBotListenerTemplate<LLOBEventPrivateMessage> {

  /** 构造函数 */
  public MiraBotListenerTemplateMsgPrivateSent(LLOBEventPrivateMessage data, Long receivedTime) {
    super(data, receivedTime);
  }

  /** 获取事件ID */
  @Override
  protected final LLOBEventType setEventId() {
    return LLOBEventType.MESSAGE_SENT_PRIVATE;
  }

}
