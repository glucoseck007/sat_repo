package co.fm.common.framework.exception;

import co.fm.common.framework.common.FmErrorCode;

public class ConflictedException extends ApplicationException {
    private static final FmErrorCode DEFAULT_ERROR = FmErrorCode.E250;

    public ConflictedException() {
        super(DEFAULT_ERROR);
    }

    public ConflictedException(FmErrorCode fmErrorCode) {
        super(fmErrorCode);
    }
}
