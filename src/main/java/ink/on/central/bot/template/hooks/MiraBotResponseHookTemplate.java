package ink.on.central.bot.template.hooks;

import tools.jackson.databind.JsonNode;

/**
 * API 响应成功钩子模板
 *
 * @author BGLuminous
 * @version 1.3.0-20260910
 * @since 1.3.0-20260910
 */
public abstract class MiraBotResponseHookTemplate {

  /**
   * API 返回 status=ok 时处理
   *
   * @param echo     请求 echo
   * @param rawJson  原始 JSON
   * @param dataJson data 节点，可能为 null
   */
  public abstract void process(String echo, String rawJson, JsonNode dataJson) throws Exception;

}
