package com.example.chatbot.model;

import java.util.List;

public record SearchResult(String title, String url, String content, List<String> engines) {
}
