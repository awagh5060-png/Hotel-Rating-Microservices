package com.example.Gateway;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webflux.error.DefaultErrorAttributes;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/** Gives gateway errors the same body as the services' errors. */
@Component
public class ApiErrorAttributes extends DefaultErrorAttributes {

    @Override
    public Map<String, Object> getErrorAttributes(ServerRequest request, ErrorAttributeOptions options) {
        Map<String, Object> defaults = super.getErrorAttributes(request, options);
        int status = (int) defaults.get("status");
        HttpStatus httpStatus = HttpStatus.valueOf(status);
        Throwable error = getError(request);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("success", false);
        body.put("status", status);
        body.put("error", httpStatus.getReasonPhrase());
        body.put("message", httpStatus.getReasonPhrase());
        body.put("path", request.path());
        if (error instanceof WebExchangeBindException invalid) {
            Map<String, String> fields = new LinkedHashMap<>();
            invalid.getFieldErrors().forEach(f -> fields.put(f.getField(), f.getDefaultMessage()));
            body.put("message", "Validation failed");
            body.put("fieldErrors", fields);
        } else if (error instanceof ResponseStatusException e && e.getReason() != null && status < 500) {
            body.put("message", e.getReason());
        }
        return body;
    }
}
