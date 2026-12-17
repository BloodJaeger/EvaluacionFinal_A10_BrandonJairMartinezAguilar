package com.rentavehiculos.dto.response;

import java.time.Instant;
import java.util.Map;

/**
 * Formato único de error devuelto por la API (manejado en GlobalExceptionHandler).
 *
 * @param fieldErrors mapa "campo" -> "mensaje" solo presente en errores de validación
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {

    public static ApiErrorResponse of(int status, String error, String message, String path) {
        return new ApiErrorResponse(Instant.now(), status, error, message, path, null);
    }

    public static ApiErrorResponse withFieldErrors(int status, String error, String message,
                                                   String path, Map<String, String> fieldErrors) {
        return new ApiErrorResponse(Instant.now(), status, error, message, path, fieldErrors);
    }
}
