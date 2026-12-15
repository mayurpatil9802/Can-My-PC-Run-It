package com.example.aigateway.controller;

import com.example.aigateway.model.ApiError;
import com.example.aigateway.service.GatewayException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(GatewayException.class)
    public ResponseEntity<ApiError> handleGatewayException(GatewayException exception) {
        HttpHeaders headers = new HttpHeaders();
        if (exception.retryAfterSeconds() != null) {
            headers.set(HttpHeaders.RETRY_AFTER, Long.toString(exception.retryAfterSeconds()));
        }
        return new ResponseEntity<>(
                new ApiError(exception.code(), exception.getMessage(),
                        exception.retryable(), exception.retryAfterSeconds()),
                headers,
                exception.status()
        );
    }
}
