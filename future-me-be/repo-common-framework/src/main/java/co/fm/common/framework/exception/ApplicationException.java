package co.fm.common.framework.exception;

import co.fm.common.framework.common.FmErrorCode;
import lombok.Getter;
import lombok.NonNull;

@Getter
public class ApplicationException extends RuntimeException {
    private static final String DEFAULT_MESSAGE = "Application Error.";
    private static final FmErrorCode DEFAULT_ERROR = FmErrorCode.E280;
    private final FmErrorCode error;

    public ApplicationException() {
        super(DEFAULT_MESSAGE);
        this.error = DEFAULT_ERROR;
    }

    public ApplicationException(@NonNull final FmErrorCode code) {
        super(code.getMessageTemplate());
        this.error = code;
    }

    public ApplicationException(@NonNull final FmErrorCode fmErrorCode, String message) {
        super(message);
        this.error = fmErrorCode;
    }

    public ApplicationException(@NonNull final String code, @NonNull final String message) {
        super(message);
        this.error = FmErrorCode.of(code);
    }

    public ApplicationException(@NonNull final String code, @NonNull final String message, @NonNull final Throwable cause) {
        super(message, cause);
        this.error = FmErrorCode.of(code);
    }

    public ApplicationException(@NonNull final Throwable cause) {
        super(DEFAULT_MESSAGE, cause);
        this.error = DEFAULT_ERROR;
    }

    public String getCode() {
        return this.error.getCode();
    }
}
