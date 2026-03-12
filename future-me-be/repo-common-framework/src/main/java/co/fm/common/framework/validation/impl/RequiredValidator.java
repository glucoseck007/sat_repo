package co.fm.common.framework.validation.impl;

import co.fm.common.framework.common.FmErrorCode;
import co.fm.common.framework.validation.Required;
import lombok.extern.log4j.Log4j2;
import org.springframework.util.ObjectUtils;


@Log4j2
public class RequiredValidator extends BaseValidator<Required,Object>{
    private String errorCode;
    private String errorMessage;

    @Override
    public void initialize(Required constraintAnnotation) {
        this.errorCode = FmErrorCode.E243.getCode();
        this.errorMessage = constraintAnnotation.message();
    }

    @Override
    protected boolean validate(Object obj) {
        return !ObjectUtils.isEmpty(obj);
    }

    @Override
    protected String getErrorCode() {
        return this.errorCode;
    }

    @Override
    protected String getErrorMessage() {
        return this.errorMessage;
    }
}
