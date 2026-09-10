package ink.on.central.bot.manager;

import ink.on.central.bot.LLOBEventType;
import ink.on.central.bot.annotation.MiraBotHook;
import ink.on.central.bot.entity.type.MiraBotInternalType;
import ink.on.central.bot.template.MiraBotListenerTemplate;
import ink.on.central.bot.template.hooks.MiraBotListenerRegAfterTemplate;
import ink.on.central.bot.template.hooks.MiraBotListenerRegBeforeTemplate;
import ink.on.central.bot.template.hooks.MiraBotResponseErrorHookTemplate;
import ink.on.central.bot.template.hooks.MiraBotResponseHookTemplate;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.reflections.Reflections;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

/**
 * MiraBot 钩子管理器
 *
 * @author BGLuminous
 * @version 1.3.0-20260910
 * @since 1.3.0-20260910
 */
@Slf4j
public class MiraBotHookManager {
  private static final String TEMPLATE_PACKAGE = "ink.on.central.bot.template.hooks";

  /** 监听器注册前钩子 */
  private final List<HookHolder<MiraBotListenerRegBeforeTemplate>> listenerRegBeforeHooks =
    new LinkedList<>();
  /** 监听器注册后钩子 */
  private final List<HookHolder<MiraBotListenerRegAfterTemplate>> listenerRegAfterHooks =
    new LinkedList<>();
  /** 响应钩子 */
  private final List<HookHolder<MiraBotResponseHookTemplate>> responseHooks = new LinkedList<>();
  /** 响应错误钩子 */
  private final List<HookHolder<MiraBotResponseErrorHookTemplate>> responseErrorHooks =
    new LinkedList<>();

  /** 使用静态内部类 Holder 实现懒加载单例 */
  private static final class Holder {
    private static final MiraBotHookManager INSTANCE = new MiraBotHookManager();
  }

  private MiraBotHookManager() {
  }

  /** 获取单例 */
  public static MiraBotHookManager getInstance() {
    return Holder.INSTANCE;
  }

  /** 初始化并扫描钩子 */
  public static void init(Class<?> rootClass) {
    Holder.INSTANCE.internalInit(rootClass);
  }

  private void internalInit(@NotNull Class<?> rootClass) {
    log.info("正在初始化钩子管理器...");
    String rootPackage = rootClass.getPackageName();
    registerHooks(
      rootPackage, MiraBotListenerRegBeforeTemplate.class, this.listenerRegBeforeHooks
    );
    registerHooks(
      rootPackage, MiraBotListenerRegAfterTemplate.class, this.listenerRegAfterHooks
    );
    registerHooks(rootPackage, MiraBotResponseHookTemplate.class, this.responseHooks);
    registerHooks(
      rootPackage, MiraBotResponseErrorHookTemplate.class, this.responseErrorHooks
    );
    log.info(
      "钩子注册完成: 注册前 {} / 注册后 {} / 响应 {} / 响应错误 {}",
      this.listenerRegBeforeHooks.size(),
      this.listenerRegAfterHooks.size(),
      this.responseHooks.size(),
      this.responseErrorHooks.size()
    );
  }

  /**
   * 监听器注册前钩子，任一返回 false 则跳过注册
   *
   * @param listenerClass 监听器类
   * @param eventType     事件类型
   *
   * @return 是否继续注册
   */
  public static boolean fireListenerRegBefore(
    @NotNull Class<? extends MiraBotListenerTemplate> listenerClass,
    @NotNull LLOBEventType eventType
  ) {
    for (HookHolder<MiraBotListenerRegBeforeTemplate> holder :
      Holder.INSTANCE.listenerRegBeforeHooks) {
      try {
        if (!holder.instance.process(listenerClass, eventType)) {
          log.info(
            "监听器 {} 被钩子 {} 跳过注册",
            listenerClass.getSimpleName(), holder.clzName
          );
          return false;
        }
      } catch (Exception ex) {
        log.error("监听器注册前钩子 {} 执行异常! 错误信息: {}", holder.clzName, ex.getMessage());
      }
    }
    return true;
  }

  /** 监听器注册后钩子 */
  public static void fireListenerRegAfter(
    @NotNull Class<? extends MiraBotListenerTemplate> listenerClass,
    @NotNull LLOBEventType eventType
  ) {
    for (HookHolder<MiraBotListenerRegAfterTemplate> holder :
      Holder.INSTANCE.listenerRegAfterHooks) {
      try {
        holder.instance.process(listenerClass, eventType);
      } catch (Exception ex) {
        log.error("监听器注册后钩子 {} 执行异常! 错误信息: {}", holder.clzName, ex.getMessage());
      }
    }
  }

  /** API 响应成功钩子 */
  public static void fireResponse(String echo, String rawJson, JsonNode dataJson) {
    for (HookHolder<MiraBotResponseHookTemplate> holder : Holder.INSTANCE.responseHooks) {
      MiraBotThreadManager.push(holder.clzName, holder.threadType, () -> {
        try {
          holder.instance.process(echo, rawJson, dataJson);
        } catch (Exception ex) {
          log.error("响应钩子 {} 执行异常! 错误信息: {}", holder.clzName, ex.getMessage());
        }
      });
    }
  }

  /** API 响应失败钩子 */
  public static void fireResponseError(
    @Nullable String echo, String rawJson, @Nullable String message
  ) {
    for (HookHolder<MiraBotResponseErrorHookTemplate> holder :
      Holder.INSTANCE.responseErrorHooks) {
      MiraBotThreadManager.push(holder.clzName, holder.threadType, () -> {
        try {
          holder.instance.process(echo, rawJson, message);
        } catch (Exception ex) {
          log.error("响应错误钩子 {} 执行异常! 错误信息: {}", holder.clzName, ex.getMessage());
        }
      });
    }
  }

  private <T> void registerHooks(
    String rootPackage, Class<T> hookType, List<HookHolder<T>> target
  ) {
    List<Class<? extends T>> classList = getHookClassList(rootPackage, hookType);
    for (Class<? extends T> aClass : classList) {
      try {
        if (TEMPLATE_PACKAGE.equals(aClass.getPackageName())) {
          log.debug("钩子 {} 为模板! 跳过注册...", aClass.getSimpleName());
          continue;
        }
        MiraBotHook annotation = aClass.getAnnotation(MiraBotHook.class);
        String clzName = aClass.getSimpleName();
        if (annotation == null) {
          log.warn("检测到钩子 {} 没有注解! 跳过注册...", clzName);
          continue;
        }
        log.info("正在注册钩子 {}...", clzName);
        T instance = aClass.getDeclaredConstructor().newInstance();
        target.add(new HookHolder<>(clzName, annotation.order(), annotation.threadType(), instance));
        log.info("钩子 {} 注册成功!", clzName);
      } catch (Exception ex) {
        log.error("钩子注册异常! 错误信息: {}", ex.getMessage());
      }
    }
    target.sort(Comparator.comparingInt(holder -> holder.order));
  }

  @NotNull
  private <T> List<Class<? extends T>> getHookClassList(String rootPackage, Class<T> hookType) {
    List<Class<? extends T>> classList = new ArrayList<>(
      new Reflections(rootPackage).getSubTypesOf(hookType)
    );
    for (String pkg : MiraBotGlobalValManager.getPackageList(
      MiraBotInternalType.Config.EXTRA_HOOK_PACKAGE
    )) {
      classList.addAll(new Reflections(pkg).getSubTypesOf(hookType));
    }
    return classList;
  }

  /** 钩子持有 */
  private record HookHolder<T>(
    String clzName,
    int order,
    MiraBotInternalType.Thread threadType,
    T instance
  ) {
  }

}
