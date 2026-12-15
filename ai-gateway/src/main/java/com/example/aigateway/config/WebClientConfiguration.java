package com.example.aigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfiguration {

    @Bean
    WebClient providerWebClient(AiGatewayProperties properties) {
        return WebClient.builder()
                .baseUrl(properties.provider().baseUrl())
                .build();
    }
}
