package com.microservices.mivroservices.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

/** The one error body every endpoint returns. */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiError(Instant timestamp, boolean success, int status, String error,
                       String message, String path, Map<String, String> fieldErrors) {

    public static ApiError of(HttpStatus status, String message, String path) {
        return of(status, message, path, Map.of());
    }

    public static ApiError of(HttpStatus status, String message, String path, Map<String, String> fieldErrors) {
        return new ApiError(Instant.now(), false, status.value(), status.getReasonPhrase(), message, path, fieldErrors);
    }
}
