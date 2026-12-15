package com.example.chatbot.service;

import com.example.chatbot.model.AiGatewayResponse;
import com.example.chatbot.model.RouterDecision;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class RouterService {

    private final AiGatewayClient aiGatewayClient;
    private final ObjectMapper objectMapper;

    public RouterService(AiGatewayClient aiGatewayClient, ObjectMapper objectMapper) {
        this.aiGatewayClient = aiGatewayClient;
        this.objectMapper = objectMapper;
    }

    public Mono<RouterDecision> route(String query) {
        String prompt = """
                                Route the user's request. Respond only as JSON with exactly these fields:
                                {"queryDatabase": boolean, "searchWeb": boolean, "gameName": string}.
                                Use the database for known game requirements or PC compatibility questions.
                                Set searchWeb true for current/news/price questions or when likely requirements are not in a local catalog.
                                Extract the game's canonical title when possible; never invent hardware specifications.
                                
                                User request: %s
                                """.formatted(query);
        return aiGatewayClient.generate(prompt, "fast", true)
                .map(AiGatewayResponse::text)
                .map(this::parseDecision);
    }

    private RouterDecision parseDecision(String content) {
        try {
            JsonNode decision = objectMapper.readTree(content);
            if (!decision.isObject()
                    || !decision.path("queryDatabase").isBoolean()
                    || !decision.path("searchWeb").isBoolean()
                    || !decision.path("gameName").isTextual()) {
                throw new IllegalArgumentException("Required routing fields are missing or have incorrect types");
            }
            return new RouterDecision(
                    decision.get("queryDatabase").booleanValue(),
                    decision.get("searchWeb").booleanValue(),
                    decision.get("gameName").textValue()
            );
        } catch (Exception exception) {
            throw new IllegalStateException("Router LLM returned invalid routing JSON", exception);
        }
    }
}
