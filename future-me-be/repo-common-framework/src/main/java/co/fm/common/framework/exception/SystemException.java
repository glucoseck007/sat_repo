package co.fm.common.framework.exception;

import co.fm.common.framework.common.FmErrorCode;
import lombok.Getter;

@Getter
public class SystemException extends RuntimeException {
    private static final String DEFAULT_MESSAGE = "An unexpected error has occurred.";
    private static final FmErrorCode DEFAULT_ERROR = FmErrorCode.E280;

    private final FmErrorCode error;

    public SystemException() {
        super(DEFAULT_MESSAGE);
        this.error = DEFAULT_ERROR;
    }

    public SystemException(final FmErrorCode code) {
        super(code.getMessageTemplate());
        this.error = code;
    }

    public SystemException(final String code, final String message) {
        super(message);
        this.error = FmErrorCode.of(code);
    }

    public SystemException(final String code, final String message, final Throwable cause) {
        super(message, cause);
        this.error = FmErrorCode.of(code);
    }

    public SystemException(final Throwable cause) {
        super(DEFAULT_MESSAGE, cause);
        this.error = DEFAULT_ERROR;
    }

    public String getCode() {
        return this.error.getCode();
    }
}
