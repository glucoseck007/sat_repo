package co.fm.common.framework.config.resolver;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.RetentionPolicy.RUNTIME;
import static java.lang.annotation.ElementType.PARAMETER;
@Retention(RUNTIME)
@Target(PARAMETER)
@Documented
public @interface CustomHeaderModel {
}
