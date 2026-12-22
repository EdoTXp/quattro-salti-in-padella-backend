package com.quattrosalti.shared.exception;

import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.quattrosalti.shared.dto.ApiFieldError;
import com.quattrosalti.shared.dto.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

        private static final Logger log = LoggerFactory
                        .getLogger(GlobalExceptionHandler.class);

        @ExceptionHandler(InvalidCredentialsException.class)
        public ResponseEntity<ApiResponse<Void>> handleInvalidCredentials() {
                return ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body(ApiResponse.error(ApiErrorMessages.INVALID_CREDENTIALS));
        }

        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ApiResponse<Void>> handleAccessDenied() {
                return ResponseEntity
                                .status(HttpStatus.FORBIDDEN)
                                .body(ApiResponse.error(ApiErrorMessages.ACCESS_DENIED));
        }

        @Override
        protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
                        MethodArgumentNotValidException ex,
                        HttpHeaders headers,
                        HttpStatusCode status,
                        WebRequest request) {

                List<ApiFieldError> errors = ex.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .map(error -> new ApiFieldError(
                                                error.getField(),
                                                Objects.requireNonNullElse(
                                                                error.getDefaultMessage(),
                                                                "invalid value")))
                                .toList();

                return handleExceptionInternal(
                                ex,
                                ApiResponse.validationError(
                                                ApiErrorMessages.VALIDATION_FAILED,
                                                errors),
                                headers,
                                status,
                                request);
        }

        @Override
        protected @Nullable ResponseEntity<Object> handleExceptionInternal(
                        Exception ex,
                        @Nullable Object body,
                        HttpHeaders headers,
                        HttpStatusCode statusCode,
                        WebRequest request) {

                if (statusCode.is5xxServerError()) {
                        log.error(
                                        "Server error while handling request",
                                        ex);
                }

                String errorMessage = statusCode.is4xxClientError()
                                ? ApiErrorMessages.REQUEST_FAILED
                                : ApiErrorMessages.INTERNAL_SERVER_ERROR;

                Object responseBody = (body == null || body instanceof ProblemDetail)
                                ? ApiResponse.error(errorMessage)
                                : body;

                return super.handleExceptionInternal(
                                ex,
                                responseBody,
                                headers,
                                statusCode,
                                request);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(Exception ex) {
                log.error(
                                "Unhandled exception",
                                ex);

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(ApiResponse.error(ApiErrorMessages.INTERNAL_SERVER_ERROR));
        }
}
