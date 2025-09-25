package ink.on.central.bot.manager;

import ink.on.central.bot.entity.type.MiraBotInternalType;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ConcurrentHashMap;

/**
 * MiraBot全局变量管理器
 *
 * @author BGLuminous
 * @version 1.0.0-20250519
 * @since 1.0.0-20250519
 */
@Slf4j
@SuppressWarnings("unchecked")
public class MiraBotGlobalValManager {
  /** 全局 K/V 变量存储Map */
  private final ConcurrentHashMap<String, Object> globalValMap = new ConcurrentHashMap<>();

  /** 使用静态内部类 Holder 实现懒加载单例 */
  private static final class Holder {
    private static final MiraBotGlobalValManager INSTANCE = new MiraBotGlobalValManager();
  }

  /** 获取实例 */
  public static MiraBotGlobalValManager getInstance() {
    return Holder.INSTANCE;
  }

  /** 初始化 */
  public static void init() {
    log.info("正在初始化全局变量管理器...");
  }

  /**
   * 获取一个全局变量
   *
   * @param key 键
   * @param <T> 变量类型
   */
  public static <T> T get(@NotNull String key) {
    return (T) getInstance().globalValMap.get(key);
  }

  /**
   * 获取预先定义的枚举全局变量
   *
   * @param type 先定义的枚举类型
   * @param <T>  变量类型
   */
  public static <T> T get(@NotNull MiraBotInternalType.Config type) {
    return (T) getInstance().globalValMap.get(type.name());
  }

  /**
   * 推送一个全局变量
   *
   * @param key 键
   * @param obj 值
   */
  public static void push(String key, Object obj) {
    getInstance().globalValMap.put(key, obj);
  }

  /**
   * 推送一个预先定义的枚举全局变量
   *
   * @param type 内部变量类型
   * @param obj  对象
   */
  public static void push(@NotNull MiraBotInternalType.Config type, Object obj) {
    getInstance().globalValMap.put(type.name(), obj);
  }

}
