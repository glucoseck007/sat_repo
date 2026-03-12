package co.fm.common.framework.controller.advice;

import co.fm.common.framework.common.FmErrorCode;
import co.fm.common.framework.dto.ApiResponseResult;
import co.fm.common.framework.dto.RestApiResponse;
import co.fm.common.framework.dto.ValidationError;
import co.fm.common.framework.exception.*;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.Nullable;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import javax.validation.ConstraintViolationException;
import java.beans.PropertyChangeEvent;

@RestControllerAdvice
@Log4j2
public final class RestGlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex,
                                                             @Nullable Object body,
                                                             HttpHeaders headers,
                                                             HttpStatus status,
                                                             WebRequest request) {
        log.error("An error occurred due to processing requests: {}", ex.getMessage(), ex);

        final FmErrorCode defaultErrorCode = FmErrorCode.E280;

        headers.add("x-one-time-uuid", extractCorrelationId(request));
        if (body instanceof RestApiResponse) {
            return ResponseEntity.status(status).headers(headers).body(body);
        }

        return ResponseEntity
                .status(status)
                .headers(headers)
                .body(RestApiResponse.builder()
                        .result(ApiResponseResult.NG)
                        .correlationId(extractCorrelationId(request))
                        .errorCode(defaultErrorCode.getCode())
                        .errorMessage(defaultErrorCode.getMessageTemplate())
                        .build());
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatus status,
                                                                  WebRequest request) {
        final FmErrorCode errorCode = FmErrorCode.E246;
        final RestApiResponse<?> response = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(errorCode.getCode())
                .errorMessage(errorCode.getMessageTemplate())
                .build();

        return handleExceptionInternal(ex, response, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatus status,
            WebRequest request) {
        final ValidationError error = ex.getAllErrors().stream()
                .map(ValidationError::of)
                .findAny()
                .orElse(ValidationError.builder().build());
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(error.getErrorCode())
                .errorMessage(error.getErrorMessage())
                .build();
        return handleExceptionInternal(ex,
                restApiResponse,
                new HttpHeaders(),
                HttpStatus.BAD_REQUEST,
                request);

    }

    @Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex,
                                                                     HttpHeaders headers,
                                                                     HttpStatus status,
                                                                     WebRequest request) {
        final String mediaType = request.getHeader(HttpHeaders.CONTENT_TYPE);
        FmErrorCode errorCode;
        if (StringUtils.isEmpty(mediaType)) {
            errorCode = FmErrorCode.E243;
        } else {
            errorCode = FmErrorCode.E202;
        }
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(errorCode.getCode())
                .errorMessage(String.format(errorCode.getMessageTemplate(), HttpHeaders.CONTENT_TYPE))
                .build();
        return handleExceptionInternal(ex,
                restApiResponse,
                new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
                                                        HttpHeaders headers,
                                                        HttpStatus status,
                                                        WebRequest request) {
        FmErrorCode errorCode = FmErrorCode.E204;
        String propertyName = ex.getPropertyName();
        if (StringUtils.isEmpty(propertyName)) {
            final PropertyChangeEvent propertyChangeEvent = ex.getPropertyChangeEvent();
            if (propertyChangeEvent != null) {
                propertyName = propertyChangeEvent.getPropertyName();
            }
        }
        if (StringUtils.isEmpty(propertyName)) {
            errorCode = FmErrorCode.E200;
        }
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(errorCode.getCode())
                .errorMessage(String.format(errorCode.getMessageTemplate(), propertyName))
                .build();
        return handleExceptionInternal(ex,
                restApiResponse,
                new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<Object> handleAuthorizationException(final AuthorizationException ex,
                                                               final WebRequest request) {
        final FmErrorCode errorCode = FmErrorCode.E240;
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(errorCode.getCode())
                .errorMessage(errorCode.getMessageTemplate())
                .build();
        return handleExceptionInternal(ex, restApiResponse, new HttpHeaders(),
                HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthenticationException(final AuthenticationException ex,
                                                                final WebRequest request) {
        final FmErrorCode errorCode = FmErrorCode.E230;
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(errorCode.getCode())
                .errorMessage(errorCode.getMessageTemplate())
                .build();
        return handleExceptionInternal(ex, restApiResponse, new HttpHeaders(),
                HttpStatus.UNAUTHORIZED, request);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Object> handleNotFoundException(final NotFoundException ex,
                                                          final WebRequest request) {
        final FmErrorCode errorCode = FmErrorCode.E227;
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(errorCode.getCode())
                .errorMessage(String.format(errorCode.getMessageTemplate(), ex.getMessage()))
                .build();
        return handleExceptionInternal(ex, restApiResponse, new HttpHeaders(),
                HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Object> handleBadRequestException(final BadRequestException ex,
                                                            final WebRequest request) {
        final FmErrorCode errorCode = FmErrorCode.E200;
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(errorCode.getCode())
                .errorMessage(ex.getMessage())
                .build();
        return handleExceptionInternal(ex, restApiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(TooManyRetriesException.class)
    public ResponseEntity<Object> handleTooManyRetriesException(final TooManyRetriesException ex,
                                                                final WebRequest request) {
        final FmErrorCode errorCode = ex.getError();
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(errorCode.getCode())
                .errorMessage(String.format(errorCode.getMessageTemplate(), ex.getMessage()))
                .build();
        return handleExceptionInternal(ex, restApiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(ConflictedException.class)
    public ResponseEntity<Object> handleConflictedException(final ConflictedException ex,
                                                            final WebRequest request) {
        final FmErrorCode errorCode = ex.getError();
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(errorCode.getCode())
                .errorMessage(String.format(errorCode.getMessageTemplate(), ex.getMessage()))
                .build();
        return handleExceptionInternal(ex, restApiResponse, new HttpHeaders(), HttpStatus.CONFLICT, request);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<Object> handleValidationException(
            final ValidationException ex, final WebRequest request) {
        final ValidationError error = ex.getErrors().stream()
                .findAny()
                .orElse(ValidationError.builder().build());
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(error.getErrorCode())
                .errorMessage(error.getErrorMessage())
                .build();
        return handleExceptionInternal(
                ex,
                restApiResponse,
                new HttpHeaders(),
                HttpStatus.BAD_REQUEST,
                request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolationException(
            final ConstraintViolationException ex, final WebRequest request) {
        final ValidationError error = ex.getConstraintViolations().stream()
                .map(ValidationError::of)
                .findAny()
                .orElse(ValidationError.builder().build());
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(error.getErrorCode())
                .errorMessage(error.getErrorMessage())
                .build();
        return handleExceptionInternal(ex,
                restApiResponse,
                new HttpHeaders(),
                HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<Object> handleApplicationException(final ApplicationException ex,
                                                             final WebRequest request) {
        final FmErrorCode errorCode = ex.getError();
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(errorCode.getCode())
                .errorMessage(errorCode.getMessageTemplate())
                .build();
        return handleExceptionInternal(ex, restApiResponse, new HttpHeaders(),
                HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @ExceptionHandler(SystemException.class)
    public ResponseEntity<Object> handleSystemException(final SystemException ex,
                                                        final WebRequest request) {
        final FmErrorCode errorCode = ex.getError();
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(errorCode.getCode())
                .errorMessage(errorCode.getMessageTemplate())
                .build();
        return handleExceptionInternal(ex, restApiResponse, new HttpHeaders(),
                HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleSystemError(final Exception ex, final WebRequest request) {
        final FmErrorCode errorCode = FmErrorCode.E280;
        final RestApiResponse<?> restApiResponse = RestApiResponse.builder()
                .result(ApiResponseResult.NG)
                .correlationId(extractCorrelationId(request))
                .errorCode(errorCode.getCode())
                .errorMessage(errorCode.getMessageTemplate())
                .build();
        return handleExceptionInternal(ex,
                restApiResponse,
                new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    private String extractCorrelationId(final WebRequest webRequest) {
        return webRequest.getHeader("x-one-time-uuid");
    }
}
