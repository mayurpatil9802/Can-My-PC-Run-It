package com.example.aigateway.model;

public record ApiError(String code, String message, boolean retryable, Long retryAfterSeconds) {
}
