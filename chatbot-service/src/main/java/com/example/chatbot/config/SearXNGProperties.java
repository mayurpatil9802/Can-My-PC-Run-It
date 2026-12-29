package com.example.chatbot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "searxng")
public record SearXNGProperties(
        boolean enabled,
        String baseUrl,
        Duration requestTimeout
) {
}
