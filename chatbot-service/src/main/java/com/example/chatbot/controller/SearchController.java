package com.example.chatbot.controller;

import com.example.chatbot.model.SearchResponse;
import com.example.chatbot.service.SearXNGSearchService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearXNGSearchService searchService;

    public SearchController(SearXNGSearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public Mono<SearchResponse> search(@RequestParam("q") String query) {
        if (query.isBlank()) {
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search query must not be blank"));
        }
        return searchService.search(query);
    }
}
