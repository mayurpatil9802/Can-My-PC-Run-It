package com.example.chatbot.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class WebSearchService {

    private final SearXNGSearchService searchService;

    public WebSearchService(SearXNGSearchService searchService) {
        this.searchService = searchService;
    }

    public Mono<String> search(String query) {
        return searchService.search(query)
                .map(response -> response.results().stream()
                        .limit(5)
                        .map(result -> result.title() + ": " + result.content())
                        .collect(java.util.stream.Collectors.joining("\n")));
    }
}
