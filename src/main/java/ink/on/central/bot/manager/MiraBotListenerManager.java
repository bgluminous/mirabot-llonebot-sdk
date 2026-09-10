package ink.on.central.bot.manager;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.annotation.MiraBotListener;
import ink.on.central.bot.entity.type.MiraBotInternalType;
import ink.on.central.bot.template.MiraBotListenerTemplate;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.reflections.Reflections;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MiraBot监听管理器
 *
 * @author BGLuminous
 * @version 1.0.0-20250519
 * @since 1.0.0-20250519
 */
@Slf4j
public class MiraBotListenerManager {
  /** 监听器映射 */
  private final ConcurrentHashMap<LLOBEventType, LinkedList<ListenerData>> listenerMap =
    new ConcurrentHashMap<>();

  /** 使用静态内部类 Holder 实现懒加载单例 */
  private static final class Holder {
    private static final MiraBotListenerManager INSTANCE = new MiraBotListenerManager();
  }

  /** 私有构造函数 */
  private MiraBotListenerManager() {
  }

  /** 获取单例 */
  public static MiraBotListenerManager getInstance() {
    return MiraBotListenerManager.Holder.INSTANCE;
  }

  /** 初始化 */
  public static void init(Class<?> rootClass) {
    Holder.INSTANCE.initDetail(rootClass);
  }

  @SuppressWarnings({ "rawtypes", "unchecked" })
  private void initDetail(@NotNull Class<?> rootClass) {
    log.info("正在初始化监听管理器...");
    String rootPackage = rootClass.getPackageName();
    // 获取监听器列表
    List<Class<? extends MiraBotListenerTemplate>> listenerClassList =
      getListenerClassList(rootPackage);
    // 检查是否为空
    if (listenerClassList.isEmpty()) {
      log.warn("未找到事件监听器! 退出监听管理器初始化~");
      return;
    }
    // 先解析并全部缓存再排序
    for (Class<? extends MiraBotListenerTemplate> aClass : listenerClassList) {
      try {
        MiraBotListener annotation = aClass.getAnnotation(MiraBotListener.class);
        String clzName = aClass.getSimpleName();
        if (annotation == null) {
          if ("ink.on.central.bot.template".equals(aClass.getPackageName())) {
            log.debug("监听器 {} 为模板! 跳过注册...", aClass.getSimpleName());
          } else {
            log.warn("检测到监听器 {} 没有注解! 跳过注册...", clzName);
          }
          continue;
        }
        log.info("正在注册监听器 {}...", aClass.getSimpleName());
        Constructor<? extends MiraBotListenerTemplate> constructor = findTwoArgConstructor(aClass);
        if (constructor == null) {
          log.error("监听器 {} 没有 (event, Long) 构造器，跳过注册", clzName);
          continue;
        }
        // 测试并缓存构建实例
        MiraBotListenerTemplate instance = constructor.newInstance(null, 0L);
        if (!MiraBotHookManager.fireListenerRegBefore(aClass, instance.getEventId())) {
          continue;
        }
        ListenerData listenerData =
          ListenerData.from(clzName, annotation.order(), constructor, annotation.threadType());
        this.listenerMap
          .computeIfAbsent(instance.getEventId(), key -> new LinkedList<>())
          .add(listenerData);
        log.info("监听器 {} 注册成功!", clzName);
        MiraBotHookManager.fireListenerRegAfter(aClass, instance.getEventId());
      } catch (Exception ex) {
        log.error("监听器注册异常! 错误信息: {}", ex.getMessage(), ex);
      }
    }
    // 排序
    this.listenerMap.values().forEach(listenerList ->
      listenerList.sort(Comparator.comparingInt(ListenerData::getOrder))
    );
  }

  @SuppressWarnings("rawtypes")
  @NotNull
  private List<Class<? extends MiraBotListenerTemplate>> getListenerClassList(
    String rootPackage
  ) {
    // 搜索并初始化根监听器
    List<Class<? extends MiraBotListenerTemplate>> listenerClassList = new ArrayList<>(
      new Reflections(rootPackage).getSubTypesOf(MiraBotListenerTemplate.class)
    );
    for (String pkg : MiraBotGlobalValManager.getPackageList(
      MiraBotInternalType.Config.EXTRA_LISTENER_PACKAGE
    )) {
      listenerClassList.addAll(new Reflections(pkg).getSubTypesOf(MiraBotListenerTemplate.class));
    }
    return listenerClassList;
  }

  @SuppressWarnings({ "rawtypes", "unchecked" })
  private Constructor<? extends MiraBotListenerTemplate> findTwoArgConstructor(
    Class<? extends MiraBotListenerTemplate> listenerClass
  ) {
    for (Constructor<?> constructor : listenerClass.getConstructors()) {
      Class<?>[] params = constructor.getParameterTypes();
      if (params.length == 2 && (params[1] == Long.class || params[1] == long.class)) {
        return (Constructor<? extends MiraBotListenerTemplate>) constructor;
      }
    }
    return null;
  }

  /** 推送事件 */
  public void push(@NotNull LLOBEventType eventType, @NotNull Object entity, long receivedTime) {
    LinkedList<ListenerData> listenerList = this.listenerMap.get(eventType);
    if (listenerList == null) {
      log.warn("执行事件 {} 但是没有可用的监听器!", eventType);
      return;
    }
    // 获取所有ListenerData的clzName string
    String listenerClzName = listenerList.stream().map(ListenerData::getClzName).toList().toString();
    log.debug("执行事件 {} 处理器列表: {}", eventType, listenerClzName);
    for (ListenerData data : listenerList) {
      try {
        MiraBotListenerTemplate<?> listener =
          data.getConstructor().newInstance(entity, receivedTime);
        MiraBotThreadManager.push(data.getClzName(), data.getThreadType(), listener::entrance);
      } catch (Exception ex) {
        log.error("执行事件异常! 错误信息: {}", ex.getMessage());
      }
    }
  }

  /** 监听器数据 */
  @Accessors(chain = true)
  @Data
  @SuppressWarnings("rawtypes")
  public static class ListenerData {
    /** 类名 */
    private String clzName;
    /** 排序 */
    private Integer order;
    /** 构造器 */
    private Constructor<? extends MiraBotListenerTemplate> constructor;
    /** 线程类型 */
    private MiraBotInternalType.Thread threadType;

    public static ListenerData from(
      @NotNull String clzName,
      @NotNull Integer order,
      @NotNull Constructor<? extends MiraBotListenerTemplate> constructor,
      @NotNull MiraBotInternalType.Thread thread
    ) {
      return new ListenerData()
        .setClzName(clzName)
        .setOrder(order)
        .setConstructor(constructor)
        .setThreadType(thread);
    }
  }

}
