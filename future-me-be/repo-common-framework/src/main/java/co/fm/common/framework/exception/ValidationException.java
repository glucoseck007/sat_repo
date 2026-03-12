package co.fm.common.framework.exception;

import co.fm.common.framework.dto.ValidationError;
import co.fm.common.framework.dto.ValidationErrors;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class ValidationException extends RuntimeException{
    private static final String DEFAULT_MESSAGE = "Validation Error.";
    private List<ValidationError> errors;

    /**
     * Constructs a new application exception.
     */
    public ValidationException() {
        super(DEFAULT_MESSAGE);
    }

    public ValidationException(final String message) {
        super(message);
    }

    public ValidationException(final String message, final ValidationErrors errors) {
        super(message);
        this.errors = errors.getErrors();
    }

    public ValidationException(final ValidationErrors errors) {
        super(DEFAULT_MESSAGE);
        this.errors = errors.getErrors();
    }
}
