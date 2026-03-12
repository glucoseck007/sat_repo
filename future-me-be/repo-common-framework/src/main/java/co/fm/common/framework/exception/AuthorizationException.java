package co.fm.common.framework.exception;

import co.fm.common.framework.common.FmErrorCode;
import lombok.NonNull;

public class AuthorizationException extends co.fm.common.framework.exception.ApplicationException {
    private static final FmErrorCode DEFAULT_MESSAGE = FmErrorCode.E230;

    public AuthorizationException() {
        super(DEFAULT_MESSAGE);
    }

    public AuthorizationException(@NonNull final String message) {
        super(DEFAULT_MESSAGE, message);
    }
}