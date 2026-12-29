package com.example.searxngmanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class ClientConfiguration {

    @Bean
    WebClient searXNGWebClient(WebClient.Builder builder, SearXNGProperties properties) {
        return builder.baseUrl(properties.baseUrl()).build();
    }
}
