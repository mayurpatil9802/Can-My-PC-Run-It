package com.example.chatbot.service;

import com.example.chatbot.model.AiGatewayRequest;
import com.example.chatbot.model.AiGatewayResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class AiGatewayClient {

    private final WebClient webClient;

    public AiGatewayClient(WebClient aiGatewayWebClient) {
        this.webClient = aiGatewayWebClient;
    }

    public Mono<AiGatewayResponse> generate(String prompt, String model, boolean jsonResponse) {
        return webClient.post()
                .uri("/api/ai/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new AiGatewayRequest(prompt, model, jsonResponse))
                .retrieve()
                .bodyToMono(AiGatewayResponse.class);
    }
}
