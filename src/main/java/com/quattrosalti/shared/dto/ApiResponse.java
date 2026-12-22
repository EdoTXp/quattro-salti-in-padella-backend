package com.quattrosalti.shared.dto;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        T data,
        String message,
        List<ApiFieldError> errors,
        Instant timestamp) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(
                true,
                Objects.requireNonNull(data),
                null,
                null,
                Instant.now());
    }

    public static ApiResponse<Void> error(String message) {
        return new ApiResponse<>(
                false,
                null,
                message,
                null,
                Instant.now());
    }

    public static ApiResponse<Void> validationError(
            String message,
            List<ApiFieldError> errors) {

        return new ApiResponse<Void>(
                false,
                null,
                message,
                List.copyOf(errors),
                Instant.now());
    }

}
