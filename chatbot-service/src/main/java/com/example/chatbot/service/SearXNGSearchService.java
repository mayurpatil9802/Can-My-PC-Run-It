package com.example.chatbot.service;

import com.example.chatbot.config.SearXNGProperties;
import com.example.chatbot.model.SearchResponse;
import com.example.chatbot.model.SearchResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.codec.DecodingException;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.core.Exceptions;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeoutException;
import java.util.stream.StreamSupport;

@Service
public class SearXNGSearchService {

    private static final Logger logger = LoggerFactory.getLogger(SearXNGSearchService.class);

    private final WebClient webClient;
    private final SearXNGProperties properties;

    public SearXNGSearchService(WebClient searXNGWebClient, SearXNGProperties properties) {
        this.webClient = searXNGWebClient;
        this.properties = properties;
    }

    public Mono<SearchResponse> search(String query) {
        if (query == null || query.isBlank()) {
            return Mono.error(new IllegalArgumentException("Search query must not be blank"));
        }
        if (!properties.enabled()) {
            return Mono.error(new SearchUnavailableException("SearXNG is not ready; try again when the search service is available"));
        }

        Duration timeout = properties.requestTimeout();
        return webClient.get()
                .uri(URI.create(properties.baseUrl().replaceAll("/+$", "") + "/search?q="
                        + URLEncoder.encode(query, StandardCharsets.UTF_8).replace("+", "%20") + "&format=json"))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .timeout(timeout)
                .map(response -> toSearchResponse(query, response))
                .switchIfEmpty(Mono.error(new SearchUnavailableException("SearXNG returned an empty response")))
                .onErrorMap(this::toSearchException);
    }

    private SearchResponse toSearchResponse(String query, JsonNode response) {
        JsonNode results = response.path("results");
        if (!results.isArray()) {
            return new SearchResponse(query, List.of());
        }
        List<SearchResult> parsed = StreamSupport.stream(results.spliterator(), false)
                .map(result -> new SearchResult(
                        result.path("title").asText(""),
                        result.path("url").asText(""),
                        result.path("content").asText(""),
                        engines(result.path("engines"))))
                .toList();
        return new SearchResponse(query, parsed);
    }

    private List<String> engines(JsonNode engines) {
        if (!engines.isArray()) {
            return List.of();
        }
        List<String> values = new ArrayList<>();
        engines.forEach(engine -> {
            if (engine.isTextual() && !engine.asText().isBlank()) {
                values.add(engine.asText());
            }
        });
        return List.copyOf(values);
    }

    private Throwable toSearchException(Throwable error) {
        Throwable unwrapped = Exceptions.unwrap(error);
        if (unwrapped instanceof SearchUnavailableException || unwrapped instanceof IllegalArgumentException) {
            return unwrapped;
        }
        if (unwrapped instanceof WebClientResponseException responseException) {
            logger.warn("SearXNG search failed with HTTP status {}", responseException.getStatusCode().value());
            return new SearchUnavailableException(
                    "SearXNG returned HTTP " + responseException.getStatusCode().value(), responseException);
        }
        if (unwrapped instanceof WebClientRequestException || unwrapped instanceof TimeoutException) {
            logger.warn("SearXNG search endpoint is unavailable: {}", unwrapped.getMessage());
            return new SearchUnavailableException("SearXNG search endpoint is unavailable or timed out", unwrapped);
        }
        if (unwrapped instanceof DecodingException) {
            logger.warn("SearXNG returned an invalid JSON search response");
            return new SearchUnavailableException("SearXNG returned an invalid JSON response", unwrapped);
        }
        return error;
    }
}
