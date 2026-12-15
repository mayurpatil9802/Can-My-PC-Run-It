package com.example.chatbot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ai-gateway")
public record AiGatewayProperties(String baseUrl) {
}
