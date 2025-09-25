package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.msg.LLOBEventGroupMessage;

/**
 * MiraBot 群消息模板
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public abstract class MiraBotListenerTemplateMsgGroup
  extends MiraBotListenerTemplate<LLOBEventGroupMessage> {

  /** 构造函数 */
  public MiraBotListenerTemplateMsgGroup(LLOBEventGroupMessage data, Long receivedTime) {
    super(data, receivedTime);
  }

  /** 获取事件ID */
  @Override
  protected final LLOBEventType setEventId() {
    return LLOBEventType.MESSAGE_GROUP;
  }

}
