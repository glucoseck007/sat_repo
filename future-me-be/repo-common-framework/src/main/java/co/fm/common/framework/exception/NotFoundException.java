package co.fm.common.framework.exception;

import co.fm.common.framework.common.FmErrorCode;

public class NotFoundException extends ApplicationException{
    private static final FmErrorCode DEFAULT_ERROR = FmErrorCode.E227;

    public NotFoundException() {
        super(DEFAULT_ERROR);
    }

    public NotFoundException(final String message) {
        super(DEFAULT_ERROR, message);
    }

    public NotFoundException(final String message, final Throwable cause) {
        super(DEFAULT_ERROR.getMessageTemplate(), message, cause);
    }

    public NotFoundException(final Throwable cause) {
        super(cause);
    }
}
