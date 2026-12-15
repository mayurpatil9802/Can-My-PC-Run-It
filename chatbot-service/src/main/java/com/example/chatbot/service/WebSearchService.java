package com.example.chatbot.service;

import com.example.chatbot.config.SearchProperties;
import tools.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class WebSearchService {

    private final WebClient webClient;
    private final SearchProperties properties;

    public WebSearchService(WebClient searchWebClient, SearchProperties properties) {
        this.webClient = searchWebClient;
        this.properties = properties;
    }

    public Mono<String> search(String query) {
        return webClient.post()
                .uri(properties.endpoint())
                .header("X-API-KEY", properties.apiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("q", query))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(this::formatResults);
    }

    private String formatResults(JsonNode response) {
        JsonNode results = response.path("organic");
        if (!results.isArray()) {
            throw new IllegalStateException("Web search response did not contain organic results");
        }
        return StreamSupport.stream(results.spliterator(), false)
                .limit(5)
                .map(item -> item.path("title").asText("") + ": " + item.path("snippet").asText(""))
                .collect(Collectors.joining("\n"));
    }
}
