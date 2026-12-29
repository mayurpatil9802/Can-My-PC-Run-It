package com.example.searxngmanager.controller;

import com.example.searxngmanager.config.SearXNGProperties;
import com.example.searxngmanager.service.SearXNGManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
public class SearXNGProxyController {

    private final WebClient webClient;
    private final SearXNGManager manager;
    private final SearXNGProperties properties;

    public SearXNGProxyController(WebClient searXNGWebClient, SearXNGManager manager, SearXNGProperties properties) {
        this.webClient = searXNGWebClient;
        this.manager = manager;
        this.properties = properties;
    }

    @GetMapping(value = "/search", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<String>> search(@RequestParam("q") String query) {
        if (query == null || query.isBlank()) {
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search query must not be blank"));
        }
        if (!manager.isAvailable()) {
            return Mono.error(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "SearXNG is not ready"));
        }

        return webClient.get()
                .uri(URI.create(properties.baseUrl().replaceAll("/+$", "") + "/search?q="
                        + URLEncoder.encode(query, StandardCharsets.UTF_8).replace("+", "%20") + "&format=json"))
                .retrieve()
                .bodyToMono(String.class)
                .timeout(properties.requestTimeout())
                .map(body -> ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body))
                .onErrorMap(error -> new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE, "SearXNG search endpoint is unavailable", error));
    }
}
