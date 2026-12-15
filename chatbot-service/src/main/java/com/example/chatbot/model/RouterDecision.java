package com.example.chatbot.model;

public record RouterDecision(boolean queryDatabase, boolean searchWeb, String gameName) {
}
