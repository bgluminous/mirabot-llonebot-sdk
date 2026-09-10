package ink.on.central.bot.manager;

import ink.on.central.bot.entity.ConfigPojo;
import ink.on.central.bot.exception.MiraBotError;
import ink.on.central.bot.utils.MiraBotJsonUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * MiraBot配置管理器
 *
 * @author BGLuminous
 * @version 1.3.0-20260910
 * @since 1.0.0-20250916
 */
@Slf4j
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
    ConfigPojo configPojo = Holder.INSTANCE.config;
    if (configPojo == null) {
      return null;
    }
    Map<String, String> custom = configPojo.getCustom();
    if (custom == null) {
      return null;
    }
    return custom.get(key);
  }

  /** 初始化 */
  private void internalInit() {
    if (config != null) {
      return;
    }
    String configured = System.getProperty("mira.settings");
    try (InputStream is = openSettings(configured)) {
      if (is == null) {
        throw new MiraBotError(
          "读取配置文件失败! 未找到 settings.json，可通过 -Dmira.settings 指定文件或把文件放到 classpath / 工作目录"
        );
      }
      this.config = MiraBotJsonUtil.fromJson(is, ConfigPojo.class);
    } catch (MiraBotError ex) {
      throw ex;
    } catch (IOException ex) {
      throw new MiraBotError("读取配置文件失败! 错误信息: " + ex.getMessage());
    }
  }

  /**
   * 依次尝试：mira.settings 文件路径、classpath、工作目录 settings.json
   */
  private InputStream openSettings(String configured) throws IOException {
    if (configured != null && !configured.isBlank()) {
      File file = new File(configured);
      if (file.isFile()) {
        log.info("加载配置文件: {}", file.getAbsolutePath());
        return new FileInputStream(file);
      }
      String classpathPath = configured.startsWith("/") ? configured : "/" + configured;
      InputStream fromClasspath = MiraBotConfigManager.class.getResourceAsStream(classpathPath);
      if (fromClasspath != null) {
        log.info("从 classpath 加载配置: {}", classpathPath);
        return fromClasspath;
      }
      throw new MiraBotError("读取配置文件失败! 未找到: " + configured);
    }
    InputStream fromClasspath = MiraBotConfigManager.class.getResourceAsStream("/settings.json");
    if (fromClasspath != null) {
      log.info("从 classpath 加载配置: /settings.json");
      return fromClasspath;
    }
    File cwdFile = new File("settings.json");
    if (cwdFile.isFile()) {
      log.info("加载配置文件: {}", cwdFile.getAbsolutePath());
      return new FileInputStream(cwdFile);
    }
    return null;
  }

}
