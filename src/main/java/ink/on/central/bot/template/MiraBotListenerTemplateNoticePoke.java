package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.notice.LLOBEventNoticePokeRecall;

/**
 * MiraBot 戳一戳事件监听器模板
 *
 * @author BGLuminous
 * @version 1.3.0-20260910
 * @since 1.3.0-20260910
 */
public abstract class MiraBotListenerTemplateNoticePoke
  extends MiraBotListenerTemplate<LLOBEventNoticePokeRecall> {

  /** 构造函数 */
  public MiraBotListenerTemplateNoticePoke(
    LLOBEventNoticePokeRecall data, Long receivedTime
  ) {
    super(data, receivedTime);
  }

  /** 获取事件ID */
  @Override
  protected final LLOBEventType setEventId() {
    return LLOBEventType.NOTICE_POKE;
  }

}
