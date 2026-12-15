package com.example.aigateway.service;

import org.springframework.http.HttpStatusCode;

public class GatewayException extends RuntimeException {

    private final HttpStatusCode status;
    private final String code;
    private final boolean retryable;
    private final Long retryAfterSeconds;

    public GatewayException(HttpStatusCode status, String code, String message,
                            boolean retryable, Long retryAfterSeconds) {
        super(message);
        this.status = status;
        this.code = code;
        this.retryable = retryable;
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public HttpStatusCode status() {
        return status;
    }

    public String code() {
        return code;
    }

    public boolean retryable() {
        return retryable;
    }

    public Long retryAfterSeconds() {
        return retryAfterSeconds;
    }
}
