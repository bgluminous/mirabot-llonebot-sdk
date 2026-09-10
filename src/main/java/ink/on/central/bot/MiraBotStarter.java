package ink.on.central.bot;

import ink.on.central.bot.annotation.config.MiraBotConfigExtraPackage;
import ink.on.central.bot.entity.type.MiraBotInternalType;
import ink.on.central.bot.manager.*;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/**
 * MiraBot启动类
 *
 * @author BGLuminous
 * @version 1.1.0-20250625
 * @since 1.1.0-20250625
 */
@Slf4j
public class MiraBotStarter {

  static {
    // 添加关闭钩子
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      // 关闭定时任务管理器
      MiraBotScheduledManager.getInstance().shutdown();
      // 关闭Socket管理器
      MiraBotSocketManager.getInstance().shutdown();
      // 关闭API返回管理器
      MiraBotResponseManager.getInstance().shutdown();
      // 关闭线程池管理器
      MiraBotThreadManager.getInstance().shutdown();
    }));
  }

  private MiraBotStarter() {
  }

  /**
   * 启动MiraBot
   *
   * @param clz 启动类
   */
  public static void run(@NotNull Class<?> clz) {
    log.info("正在启动MiraBot实例... ");
    // 初始化配置文件
    MiraBotConfigManager.init();
    // 初始化全局变量管理器
    MiraBotGlobalValManager.init();
    // 启动线程管理器
    MiraBotThreadManager.init();
    // 启动全局变量管理器
    MiraBotResponseManager.init();

    // 预处理注解
    preInitAnnotation(clz);

    // 扫描和初始化钩子（需在监听器注册前完成）
    MiraBotHookManager.init(clz);
    // 扫描和初始化事件监听器
    MiraBotListenerManager.init(clz);
    // 启动Socket连接
    MiraBotSocketManager.init();
    // 初始化定时任务监听器
    MiraBotScheduledManager.init(clz);
  }

  /**
   * 预处理注解
   *
   * @param clz 启动类
   */
  private static void preInitAnnotation(@NotNull Class<?> clz) {
    // 获取注解中额外的监听器/定时器扫描包位置
    MiraBotConfigExtraPackage miraBotConfigExtraPackages =
      clz.getAnnotation(MiraBotConfigExtraPackage.class);
    if (miraBotConfigExtraPackages != null) {
      MiraBotGlobalValManager.push(
        MiraBotInternalType.Config.EXTRA_LISTENER_PACKAGE,
        miraBotConfigExtraPackages.listenerPackagePosition()
      );
      MiraBotGlobalValManager.push(
        MiraBotInternalType.Config.EXTRA_SCHEDULER_PACKAGE,
        miraBotConfigExtraPackages.schedulerPackagePosition()
      );
      MiraBotGlobalValManager.push(
        MiraBotInternalType.Config.EXTRA_HOOK_PACKAGE,
        miraBotConfigExtraPackages.hookPackagePosition()
      );
    }
  }

}
