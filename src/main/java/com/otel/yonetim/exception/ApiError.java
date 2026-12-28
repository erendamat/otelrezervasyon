package com.otel.yonetim.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiError(
        int status,
        String error,
        String message,
        LocalDateTime timestamp,
        Map<String, String> validationErrors
) {
    public static ApiError of(int status, String error, String message) {
        return new ApiError(status, error, message, LocalDateTime.now(), null);
    }

    public static ApiError validation(String message, Map<String, String> fieldErrors) {
        return new ApiError(400, "Doğrulama Hatası", message, LocalDateTime.now(), fieldErrors);
    }
}
