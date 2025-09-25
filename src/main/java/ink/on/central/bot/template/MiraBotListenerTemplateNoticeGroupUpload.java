package ink.on.central.bot.template;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.entity.event.notice.LLOBEventNoticeGroupUpload;

/**
 * MiraBot 群文件上传事件监听器模板
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public abstract class MiraBotListenerTemplateNoticeGroupUpload
  extends MiraBotListenerTemplate<LLOBEventNoticeGroupUpload> {

  /** 构造函数 */
  public MiraBotListenerTemplateNoticeGroupUpload(
    LLOBEventNoticeGroupUpload data, Long receivedTime
  ) {
    super(data, receivedTime);
  }

  /** 获取事件ID */
  @Override
  protected final LLOBEventType setEventId() {
    return LLOBEventType.NOTICE_GROUP_UPLOAD;
  }

}
