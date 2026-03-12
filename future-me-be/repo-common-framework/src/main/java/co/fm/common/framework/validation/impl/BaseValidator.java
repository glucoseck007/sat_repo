package co.fm.common.framework.validation.impl;

import co.fm.common.framework.common.FmErrorCode;
import lombok.NonNull;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.lang.annotation.Annotation;

public abstract class BaseValidator<A extends Annotation, V> implements ConstraintValidator<A , V> {
    @Override
    public boolean isValid(V obj, ConstraintValidatorContext constraintValidatorContext) {
        boolean ok = validate(obj);
        if(!ok){
            final FmErrorCode errorCode = FmErrorCode.of(this.getErrorCode());
            final String errorMessage = errorCode != null ? errorCode.getCode() : this.getErrorMessage();
            this.customValidatorContext(constraintValidatorContext,errorMessage);
        }
        return ok;
    }

    protected final void customValidatorContext(@NonNull ConstraintValidatorContext constraintValidatorContext,
                                                @NonNull String message){
        constraintValidatorContext.disableDefaultConstraintViolation();
        constraintValidatorContext.buildConstraintViolationWithTemplate(message).addConstraintViolation();
    }

    protected abstract boolean validate(V obj);

    protected abstract String getErrorCode();

    protected abstract String getErrorMessage();
}
