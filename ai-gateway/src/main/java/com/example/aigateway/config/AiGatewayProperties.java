package com.example.aigateway.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "ai.gateway")
public record AiGatewayProperties(
        @Valid @NotNull Provider provider,
        @Valid @NotNull Models models,
        @Valid @NotNull RateLimit rateLimit
) {
    public record Provider(
            @NotBlank String baseUrl,
            @NotBlank String endpoint,
            String apiKey,
            @NotBlank String authHeader,
            String authPrefix,
            @NotNull Duration timeout,
            @NotNull RequestFormat requestFormat
    ) {
    }

    public record Models(@NotBlank String fast, @NotBlank String main) {
    }

    public record RateLimit(@Min(1) int maxRequests, @NotNull Duration window) {
    }

    public enum RequestFormat {
        OPENAI_CHAT,
        HF_TEXT
    }
}
