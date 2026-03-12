package co.fm.common.framework.validation;

import co.fm.common.framework.validation.impl.UuidValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.RetentionPolicy.RUNTIME;
@Target({FIELD,PARAMETER})
@Retention(RUNTIME)
@Constraint(validatedBy = {UuidValidator.class})
@Documented
public @interface Uuid {
    String message() default "Invalid Uuid.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
