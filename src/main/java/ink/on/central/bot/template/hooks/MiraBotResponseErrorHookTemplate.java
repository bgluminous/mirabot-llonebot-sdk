package ink.on.central.bot.template.hooks;

/**
 * API 响应失败钩子模板
 *
 * @author BGLuminous
 * @version 1.3.0-20260910
 * @since 1.3.0-20260910
 */
public abstract class MiraBotResponseErrorHookTemplate {

  /**
   * API 返回非 ok 时处理
   *
   * @param echo    请求 echo，可能为 null
   * @param rawJson 原始 JSON
   * @param message 错误信息
   */
  public abstract void process(String echo, String rawJson, String message) throws Exception;

}
