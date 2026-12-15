package com.example.chatbot.controller;

import com.example.chatbot.model.ChatRequest;
import com.example.chatbot.model.GameContext;
import com.example.chatbot.model.RouterDecision;
import com.example.chatbot.service.GameService;
import com.example.chatbot.service.LLMService;
import com.example.chatbot.service.RouterService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/chat")
public class GameController {

    private final RouterService routerService;
    private final GameService gameService;
    private final LLMService llmService;

    public GameController(RouterService routerService, GameService gameService, LLMService llmService) {
        this.routerService = routerService;
        this.gameService = gameService;
        this.llmService = llmService;
    }

    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chat(@Valid @RequestBody ChatRequest request) {
        return Flux.concat(
                Mono.just("Analyzing your question..."),
                routerService.route(request.query())
                        .flatMapMany(decision -> execute(request, decision))
        );
    }

    private Flux<String> execute(ChatRequest request, RouterDecision decision) {
        Flux<String> lookupSteps;
        if (decision.queryDatabase()) {
            lookupSteps = Flux.just("Checking the local game and hardware catalog...");
        } else if (decision.searchWeb()) {
            lookupSteps = Flux.just("Searching the web for current information...");
        } else {
            lookupSteps = Flux.empty();
        }

        return Flux.concat(
                lookupSteps,
                gameService.execute(decision, request.query(), request.pcSpecs())
                        .flatMapMany(context -> {
                            Flux<String> fallbackStep = context.webSearchResults().isBlank()
                                    ? Flux.empty()
                                    : Flux.just(context.gameData().isBlank()
                                            ? "The game was not found locally; using web-search results."
                                            : "Adding current web information to the catalog data.");
                            return Flux.concat(fallbackStep, llmService.streamAnswer(request, context));
                        })
        );
    }
}
