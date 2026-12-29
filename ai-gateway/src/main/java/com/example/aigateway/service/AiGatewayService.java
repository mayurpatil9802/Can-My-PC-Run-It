package com.example.aigateway.service;

import com.example.aigateway.config.AiGatewayProperties;
import com.example.aigateway.model.AiRequest;
import com.example.aigateway.model.AiResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeoutException;

@Service
public class AiGatewayService {

    private final WebClient providerWebClient;
    private final AiGatewayProperties properties;

    public AiGatewayService(WebClient providerWebClient, AiGatewayProperties properties) {
        this.providerWebClient = providerWebClient;
        this.properties = properties;
    }

    public Mono<AiResponse> generate(AiRequest request) {
        String apiKey = properties.provider().apiKey();
        if (apiKey == null || apiKey.isBlank()) {
            return Mono.error(new GatewayException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "provider_not_configured",
                    "AI provider API key is not configured. Set AI_PROVIDER_API_KEY in the repository .env file or process environment.",
                    false,
                    null));
        }

        String modelAlias = request.model() == null ? "main" : request.model();
        String providerModel = switch (modelAlias) {
            case "fast" -> properties.models().fast();
            case "main" -> properties.models().main();
            default -> throw new IllegalArgumentException("Unsupported model alias");
        };

        return providerWebClient.post()
                .uri(properties.provider().endpoint(), Map.of("model", providerModel))
                .headers(this::addProviderAuthentication)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(providerPayload(request, providerModel))
                .exchangeToMono(response -> {
                    if (response.statusCode().is2xxSuccessful()) {
                        return response.bodyToMono(tools.jackson.databind.JsonNode.class)
                                .switchIfEmpty(Mono.error(invalidProviderResponse()))
                                .map(body -> new AiResponse(extractText(body), modelAlias));
                    }
                    return response.bodyToMono(String.class)
                            .defaultIfEmpty("")
                            .flatMap(body -> Mono.error(providerError(
                                    response.statusCode(), response.headers().asHttpHeaders())));
                })
                .timeout(properties.provider().timeout())
                .onErrorMap(TimeoutException.class, error -> new GatewayException(
                        HttpStatus.GATEWAY_TIMEOUT, "provider_timeout",
                        "The AI provider did not respond before the configured timeout.", true, null))
                .onErrorMap(WebClientRequestException.class, error -> new GatewayException(
                        HttpStatus.BAD_GATEWAY, "provider_unavailable",
                        "The AI provider could not be reached.", true, null));
    }

    private void addProviderAuthentication(HttpHeaders headers) {
        String key = properties.provider().apiKey();
        if (key != null && !key.isBlank()) {
            String prefix = properties.provider().authPrefix() == null
                    ? "" : properties.provider().authPrefix();
            headers.set(properties.provider().authHeader(), prefix + key);
        }
    }

    private Map<String, Object> providerPayload(AiRequest request, String model) {
        if (properties.provider().requestFormat() == AiGatewayProperties.RequestFormat.HF_TEXT) {
            return Map.of(
                    "inputs", request.prompt(),
                    "parameters", Map.of("return_full_text", false)
            );
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("model", model);
        payload.put("messages", new Object[]{Map.of("role", "user", "content", request.prompt())});
        if (request.jsonResponse()) {
            payload.put("response_format", Map.of("type", "json_object"));
        }
        return payload;
    }

    private String extractText(tools.jackson.databind.JsonNode response) {
        tools.jackson.databind.JsonNode text = response.path("choices").path(0)
                .path("message").path("content");
        if (text.isTextual()) {
            return text.asText();
        }
        text = response.path("generated_text");
        if (text.isTextual()) {
            return text.asText();
        }
        text = response.path("text");
        if (text.isTextual()) {
            return text.asText();
        }
        if (response.isArray() && !response.isEmpty()) {
            return extractText(response.get(0));
        }
        if (response.isTextual()) {
            return response.asText();
        }
        throw invalidProviderResponse();
    }

    private GatewayException providerError(org.springframework.http.HttpStatusCode status,
                                           HttpHeaders headers) {
        if (status.value() == 429) {
            Long retryAfter = parseRetryAfter(headers.getFirst(HttpHeaders.RETRY_AFTER));
            return new GatewayException(HttpStatus.SERVICE_UNAVAILABLE, "provider_rate_limited",
                    "The AI provider is rate limiting requests.", true, retryAfter);
        }
        if (status.is5xxServerError()) {
            return new GatewayException(HttpStatus.SERVICE_UNAVAILABLE, "provider_unavailable",
                    "The AI provider is temporarily unavailable.", true, null);
        }
        if (status.value() == 401 || status.value() == 403) {
            return new GatewayException(HttpStatus.BAD_GATEWAY, "provider_authentication_failed",
                    "The AI provider rejected the configured credentials.", false, null);
        }
        return new GatewayException(HttpStatus.BAD_GATEWAY, "provider_request_failed",
                "The AI provider rejected the request.", false, null);
    }

    private Long parseRetryAfter(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Math.max(0, Long.parseLong(value));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private GatewayException invalidProviderResponse() {
        return new GatewayException(HttpStatus.BAD_GATEWAY, "invalid_provider_response",
                "The AI provider returned an unsupported response.", false, null);
    }
}
