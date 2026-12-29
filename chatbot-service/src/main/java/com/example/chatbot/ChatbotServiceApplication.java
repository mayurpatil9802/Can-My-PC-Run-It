package com.example.chatbot;

import com.example.chatbot.config.AiGatewayProperties;
import com.example.chatbot.config.SearXNGProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({AiGatewayProperties.class, SearXNGProperties.class})
public class ChatbotServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChatbotServiceApplication.class, args);
    }
}
