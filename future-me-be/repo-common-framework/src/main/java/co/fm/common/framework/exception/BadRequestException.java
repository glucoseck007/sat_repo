package co.fm.common.framework.exception;

import co.fm.common.framework.common.FmErrorCode;

public class BadRequestException extends ApplicationException{
    private static final FmErrorCode DEFAULT_MESSAGE = FmErrorCode.E200;

    public BadRequestException() {
        super(DEFAULT_MESSAGE);
    }

    public BadRequestException(String message) {
        super(DEFAULT_MESSAGE, message);
    }
}
