package co.fm.common.framework.dto;

import co.fm.common.framework.common.FmErrorCode;
import lombok.*;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.lang.Nullable;
import org.springframework.validation.ObjectError;

import javax.validation.ConstraintViolation;
import java.util.stream.Stream;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@ToString
@Log4j2
public final class ValidationError {
    @Nullable
    private String field;
    @Nullable
    private String errorCode;
    @Nullable
    private String errorMessage;

    private static String getField(final ObjectError error) {

        if (error == null) {

            return null;

        }

        final String[] codes = error.getCodes();

        if (codes == null) {

            return null;

        }

        return Stream.of(error.getCodes()).findFirst().filter(code -> code.length() > 0)
                .map(code -> {

                    final int index = code.lastIndexOf(".");
                    return (index != -1) ? code.substring(index + 1) : null;

                }).orElse(null);
    }

    private static String getField(final String errorMessage) {

        if (StringUtils.isEmpty(errorMessage)) {

            return null;

        }

        final int index = errorMessage.lastIndexOf(".");
        return (index != -1) ? errorMessage.substring(index + 1) : null;

    }

    /**
     * Generates a Validation Error from the specified Object Error.
     *
     * @param error {@link ObjectError}
     * @return {@link ValidationError}
     */
    @NonNull
    public static ValidationError of(@NonNull ObjectError error) {
        String field = getField(error);
        String errorMessage = error.getDefaultMessage();
        return of(field, errorMessage);
    }

    /**
     * Generates a Validation Error from the specified ConstraintViolation Error.
     *
     * @param error {@link ObjectError}
     * @return {@link ValidationError}
     */
    @NonNull
    public static ValidationError of(@NonNull ConstraintViolation<?> error) {
        String field = getField(error.getPropertyPath().toString());
        String errorMessage = error.getMessage();
        return of(field, errorMessage);
    }

    private static ValidationError of(String field, String errorMessage) {
        String errorCode = null;
        if (NumberUtils.isDigits(errorMessage)) {
            try {
                final FmErrorCode errorObj = FmErrorCode.of(errorMessage);
                if (errorObj != null) {
                    errorCode = errorObj.getCode();
                    errorMessage = String.format(errorObj.getMessageTemplate(), field);
                }
            } catch (Exception ex) {
                log.warn("Error in parsing error code: {}", ex.getMessage());
            }
        }
        return ValidationError.builder()
                .field(field)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .build();
    }
}
