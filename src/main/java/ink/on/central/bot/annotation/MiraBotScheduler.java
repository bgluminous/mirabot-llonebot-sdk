package ink.on.central.bot.annotation;

import ink.on.central.bot.entity.type.MiraBotInternalType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Mira 定时任务注解
 *
 * @author BGLuminous
 * @version 1.1.0-20250919
 * @since 1.1.0-20250919
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MiraBotScheduler {

  /** 执行线程池类型 (默认为小线程池异步) */
  MiraBotInternalType.Thread threadType() default MiraBotInternalType.Thread.DEFAULT;

  /** CRON (默认为0秒) */
  String cron();

  /** 分组 (默认为default) */
  String group() default "default";

}
