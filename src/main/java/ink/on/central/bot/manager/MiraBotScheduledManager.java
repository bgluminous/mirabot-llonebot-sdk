package ink.on.central.bot.manager;

import ink.on.central.bot.annotation.MiraBotScheduler;
import ink.on.central.bot.entity.type.MiraBotInternalType;
import ink.on.central.bot.exception.MiraBotError;
import ink.on.central.bot.template.MiraBotSchedulerTemplate;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;
import org.reflections.Reflections;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * MiraBot定时器管理器
 *
 * @author BGLuminous
 * @version 1.0.0-20250925
 * @since 1.0.0-20250925
 */
@Slf4j
public class MiraBotScheduledManager {

  /** 定时任务执行器 */
  private Scheduler scheduler;

  /** 单例 */
  public static MiraBotScheduledManager getInstance() {
    return Holder.INSTANCE;
  }

  /** 使用静态内部类 Holder 实现懒加载单例 */
  private static final class Holder {
    private static final MiraBotScheduledManager INSTANCE = new MiraBotScheduledManager();
  }

  /** 初始化 */
  public static void init(Class<?> rootClass) {
    Holder.INSTANCE.internalInit(rootClass);
  }

  /** 初始化 */
  private void internalInit(Class<?> rootClass) {
    // 初始化定时任务执行器
    try {
      Properties props = new Properties();
      props.put("org.quartz.scheduler.threadName","Scheduler");
      props.put("org.quartz.threadPool.threadNamePrefix", "ScheduledPool");
      props.put("org.quartz.scheduler.instanceName", "MiraBot");
      props.put("org.quartz.threadPool.threadCount", "5");
      props.put("org.quartz.threadPool.threadPriority", "5");
      // 隐藏INF日志
      this.scheduler = new StdSchedulerFactory(props).getScheduler();
      this.scheduler.start();
    } catch (Exception ex) {
      throw new MiraBotError("定时任务执行器初始化错误! 错误信息: %s".formatted(ex.getMessage()));
    }
    // 初始化监听器
    initScheduler(rootClass);
  }

  private void initScheduler(@NotNull Class<?> rootClass) {
    log.info("正在初始化定时任务监听器...");
    String rootPackage = rootClass.getPackageName();
    // 获取监听器列表
    List<Class<? extends MiraBotSchedulerTemplate>> schedulerClassList =
      getSchedulerClassList(rootPackage);
    // 检查是否为空
    if (schedulerClassList.isEmpty()) {
      log.warn("未找到定时任务监听器! 退出定时任务监听器初始化~");
      return;
    }
    // 解析并全部缓存
    for (Class<? extends MiraBotSchedulerTemplate> aClass : schedulerClassList) {
      try {
        MiraBotScheduler annotation = aClass.getAnnotation(MiraBotScheduler.class);
        String clzName = aClass.getSimpleName();
        if (annotation == null) {
          if ("ink.on.central.bot.template".equals(aClass.getPackageName())) {
            log.debug("定时器 {} 为模板! 跳过注册...", aClass.getSimpleName());
          } else {
            log.warn("检测到定时器 {} 没有注解! 跳过注册...", clzName);
          }
          continue;
        }
        log.info("正在注册定时器 {}...", aClass.getSimpleName());
        JobDetail job =
          JobBuilder.newJob(aClass).withIdentity(clzName, annotation.group()).build();
        CronTrigger trigger = TriggerBuilder.newTrigger()
          .withIdentity("Trigger" + clzName, annotation.group())
          .startNow()
          .withSchedule(CronScheduleBuilder.cronSchedule(annotation.cron()))
          .build();
        log.info("定时器 {} 注册成功!", clzName);
        this.scheduler.scheduleJob(job, trigger);
      } catch (Exception ex) {
        log.error("定时任务注册异常! 错误信息: {}", ex.getMessage());
        for (StackTraceElement stackTraceElement : ex.getStackTrace()) {
          System.err.println(stackTraceElement);
        }
      }
    }
  }

  @NotNull
  private List<Class<? extends MiraBotSchedulerTemplate>> getSchedulerClassList(String rootPackage) {
    // 搜索并初始化根监听器
    List<Class<? extends MiraBotSchedulerTemplate>> schedulerClassList = new ArrayList<>(
      new Reflections(rootPackage).getSubTypesOf(MiraBotSchedulerTemplate.class)
    );
    // 搜索并初始化额外监听器
    List<String> packageLocationList =
      MiraBotGlobalValManager.get(MiraBotInternalType.Config.EXTRA_SCHEDULER_PACKAGE);
    if (packageLocationList != null) {
      packageLocationList.forEach(e ->
        schedulerClassList.addAll(new Reflections(e).getSubTypesOf(MiraBotSchedulerTemplate.class))
      );
    }
    return schedulerClassList;
  }

  /** 关闭定时任务执行器 */
  public void shutdown() {
    log.info("开始关闭定时任务执行器...");
    if (this.scheduler != null) {
      try {
        this.scheduler.shutdown();
      } catch (SchedulerException ex) {
        log.error("定时任务执行器关闭异常! 错误信息: {}", ex.getMessage());
      }
    }
  }

}
