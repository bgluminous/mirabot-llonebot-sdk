package ink.on.central.bot.manager;

import ink.on.central.bot.entity.ConfigPojo;
import ink.on.central.bot.exception.MiraBotError;
import ink.on.central.bot.utils.MiraBotJsonUtil;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * MiraBot配置管理器
 *
 * @author BGLuminous
 * @version 1.0.0-20250916
 * @since 1.0.0-20250916
 */
public class MiraBotConfigManager {
  /** 配置 */
  private ConfigPojo config;

  /** 使用静态内部类 Holder 实现懒加载单例 */
  private static final class Holder {
    private static final MiraBotConfigManager INSTANCE = new MiraBotConfigManager();
  }

  /** 初始化 */
  public static void init() {
    Holder.INSTANCE.internalInit();
  }

  /** 获取配置文件 */
  public static ConfigPojo getConfig() {
    return Holder.INSTANCE.config;
  }

  /** 获取自定义配置 */
  public static String getCustomConfig(String key) {
    return Holder.INSTANCE.config.getCustom().get(key);
  }

  /** 初始化 */
  private void internalInit() {
    if (config != null) {
      return;
    }
    // 读取系统变量
    String filepath = System.getProperty("mira.settings");
    filepath = filepath == null ? "/settings.json" : filepath;
    try (InputStream is = new FileInputStream(filepath)) {
      this.config = MiraBotJsonUtil.fromJson(is, ConfigPojo.class);
    } catch (IOException ex) {
      throw new MiraBotError("读取配置文件失败! 错误信息: " + ex.getMessage());
    }
  }


}
