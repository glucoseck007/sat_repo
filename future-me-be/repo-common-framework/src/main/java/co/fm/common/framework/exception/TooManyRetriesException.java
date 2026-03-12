package co.fm.common.framework.exception;

import co.fm.common.framework.common.FmErrorCode;
import lombok.Getter;

@Getter
public class TooManyRetriesException extends RuntimeException {
    private static final FmErrorCode DEFAULT_ERROR = FmErrorCode.E650;
    private static final String DEFAULT_MESSAGE = "limited";
    private final FmErrorCode error;

    public TooManyRetriesException() {
        super(DEFAULT_MESSAGE);
        this.error = DEFAULT_ERROR;
    }

    public TooManyRetriesException(final FmErrorCode error) {
        super(DEFAULT_MESSAGE);
        this.error = error;
    }

    public TooManyRetriesException(final int numberOfRetries) {
        super(String.valueOf(numberOfRetries));
        this.error = DEFAULT_ERROR;
    }

    public TooManyRetriesException(final FmErrorCode error, final Throwable cause) {
        super(DEFAULT_MESSAGE, cause);
        this.error = error;
    }

    public TooManyRetriesException(final int numberOfRetries, final Throwable cause) {
        super(String.valueOf(numberOfRetries), cause);
        this.error = DEFAULT_ERROR;
    }

    public TooManyRetriesException( final Throwable cause) {
        super(DEFAULT_MESSAGE, cause);
        this.error = DEFAULT_ERROR;
    }
}
