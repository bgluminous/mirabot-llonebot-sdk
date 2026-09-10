package ink.on.central.bot.annotation;

import ink.on.central.bot.entity.type.MiraBotInternalType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Mira 钩子注解
 *
 * @author BGLuminous
 * @version 1.3.0-20260910
 * @since 1.3.0-20260910
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MiraBotHook {

  /** 执行顺序 */
  int order() default 0;

  /** 执行线程池类型（响应钩子生效；注册前后钩子始终同步执行） */
  MiraBotInternalType.Thread threadType() default MiraBotInternalType.Thread.DEFAULT;

}
