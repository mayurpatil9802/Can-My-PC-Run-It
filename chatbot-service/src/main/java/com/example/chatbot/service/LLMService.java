package com.example.chatbot.service;

import com.example.chatbot.model.GameContext;
import com.example.chatbot.model.ChatRequest;
import com.example.chatbot.model.AiGatewayResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class LLMService {

    private final AiGatewayClient aiGatewayClient;

    public LLMService(AiGatewayClient aiGatewayClient) {
        this.aiGatewayClient = aiGatewayClient;
    }

    public Flux<String> streamAnswer(ChatRequest request, GameContext context) {
        String contextText = """
                Game: %s
                Catalog requirements: %s
                Numeric compatibility result: %s
                Web search result: %s
                """.formatted(
                context.gameName(),
                context.gameData().isBlank() ? "Not found in the local catalog." : context.gameData(),
                context.compatibility().isBlank() ? "Not calculated." : context.compatibility(),
                context.webSearchResults().isBlank() ? "No web search was performed." : context.webSearchResults()
        );
        String prompt = """
                                Answer clearly and concisely using the supplied context. Never invent game requirements,
                                performance scores, compatibility results, or current facts. If specifications are missing,
                                say what is unknown. A numeric PASS means each supplied score/capacity meets the selected
                                threshold; it is not a promise of a particular frame rate.

                                Question: %s
                                
                                Context:
                                %s
                                """.formatted(request.query(), contextText);

        return aiGatewayClient.generate(prompt, "main", false)
                .map(AiGatewayResponse::text)
                .flux();
    }
}
