package co.fm.common.framework.validation.impl;

import co.fm.common.framework.common.FmErrorCode;
import co.fm.common.framework.validation.Uuid;

import java.util.regex.Pattern;

public class UuidValidator extends BaseValidator<Uuid, String> {
    private static final Pattern PATTERN_UUID = Pattern.compile("^([0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12})$", Pattern.CASE_INSENSITIVE);
    private String errorCode;
    private String errorMessage;

    /**
     * @param constraintAnnotation Uuid
     */
    @Override
    public void initialize(Uuid constraintAnnotation) {
        this.errorCode = FmErrorCode.E204.getCode();
        this.errorMessage = constraintAnnotation.message();
    }

    @Override
    public boolean validate(String value) {
        if (value == null) {
            return true;
        }
        return PATTERN_UUID.matcher(value).matches();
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
