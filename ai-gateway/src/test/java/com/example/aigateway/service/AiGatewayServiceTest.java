package com.example.aigateway.service;

import com.example.aigateway.config.AiGatewayProperties;
import com.example.aigateway.model.AiRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AiGatewayServiceTest {

    @Test
    void rejectsGenerateWhenProviderApiKeyIsMissing() {
        AiGatewayService service = new AiGatewayService(
                WebClient.builder().baseUrl("https://api.groq.com/openai/v1").build(),
                properties(""));

        GatewayException exception = assertThrows(GatewayException.class,
                () -> service.generate(new AiRequest("hello", "main", false)).block());

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.status());
        assertEquals("provider_not_configured", exception.code());
    }

    private AiGatewayProperties properties(String apiKey) {
        return new AiGatewayProperties(
                new AiGatewayProperties.Provider(
                        "https://api.groq.com/openai/v1",
                        "/chat/completions",
                        apiKey,
                        "Authorization",
                        "Bearer ",
                        Duration.ofSeconds(1),
                        AiGatewayProperties.RequestFormat.OPENAI_CHAT),
                new AiGatewayProperties.Models("openai/gpt-oss-120b", "openai/gpt-oss-120b"),
                new AiGatewayProperties.RateLimit(60, Duration.ofMinutes(1)));
    }
}
