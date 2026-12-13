package com.tallervs.shared.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

/** Cuerpo estándar de las respuestas de error. Mantiene el formato que ya consume el frontend. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> fields
) {

    public static ApiError of(HttpStatus status, String message) {
        return of(status, message, null);
    }

    public static ApiError of(HttpStatus status, String message, Map<String, String> fields) {
        return new ApiError(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message, fields);
    }
}
