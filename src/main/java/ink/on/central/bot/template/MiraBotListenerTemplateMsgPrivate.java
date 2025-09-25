package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.msg.LLOBEventPrivateMessage;

/**
 * MiraBot 私信模板
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public abstract class MiraBotListenerTemplateMsgPrivate
  extends MiraBotListenerTemplate<LLOBEventPrivateMessage> {

  /** 构造函数 */
  public MiraBotListenerTemplateMsgPrivate(LLOBEventPrivateMessage data, Long receivedTime) {
    super(data, receivedTime);
  }

  /** 获取事件ID */
  @Override
  protected final LLOBEventType setEventId() {
    return LLOBEventType.MESSAGE_PRIVATE;
  }

}
