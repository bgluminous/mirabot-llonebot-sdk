package ink.on.central.bot.template.hooks;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.template.MiraBotListenerTemplate;

/**
 * 监听器注册前钩子模板
 *
 * @author BGLuminous
 * @version 1.3.0-20260910
 * @since 1.3.0-20260910
 */
public abstract class MiraBotListenerRegBeforeTemplate {

  /**
   * 监听器注册前处理
   *
   * @param listenerClass 监听器类
   * @param eventType     事件类型
   *
   * @return false 则跳过该监听器注册
   */
  @SuppressWarnings("rawtypes")
  public abstract boolean process(
    Class<? extends MiraBotListenerTemplate> listenerClass,
    LLOBEventType eventType
  ) throws Exception;

}
