package ink.on.central.bot.annotation.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 注解 用于标定额外的监听器/定时器/钩子包扫描路径
 *
 * @author BGLuminous
 * @version 1.0.0-20250520
 * @since 1.0.0-20250520
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MiraBotConfigExtraPackage {

  /** 监听器扫描位置 */
  String[] listenerPackagePosition() default { };

  /** 定时器扫描位置 */
  String[] schedulerPackagePosition() default { };

  /** 钩子扫描位置 */
  String[] hookPackagePosition() default { };
}
