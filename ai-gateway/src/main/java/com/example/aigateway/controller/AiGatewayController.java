package com.example.aigateway.controller;

import com.example.aigateway.model.AiRequest;
import com.example.aigateway.model.AiResponse;
import com.example.aigateway.service.AiGatewayService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ai")
public class AiGatewayController {

    private final AiGatewayService gatewayService;

    public AiGatewayController(AiGatewayService gatewayService) {
        this.gatewayService = gatewayService;
    }

    @PostMapping("/generate")
    public Mono<AiResponse> generate(@Valid @RequestBody AiRequest request) {
        return gatewayService.generate(request);
    }
}
