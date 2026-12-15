package com.example.chatbot.model;

public record AiGatewayRequest(String prompt, String model, boolean jsonResponse) {
}
