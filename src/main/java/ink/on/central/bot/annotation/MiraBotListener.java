package ink.on.central.bot.annotation;

import ink.on.central.bot.entity.type.MiraBotInternalType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Mira 事件监听器注解
 *
 * @author BGLuminous
 * @version 1.1.0-20250625
 * @since 1.1.0-20250625
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MiraBotListener {

  /** 执行顺序 */
  int order() default 0;

  /** 执行线程池类型 (默认为小线程池异步) */
  MiraBotInternalType.Thread threadType() default MiraBotInternalType.Thread.DEFAULT;

}
