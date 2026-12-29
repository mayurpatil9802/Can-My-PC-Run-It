package com.example.chatbot.model;

import java.util.List;

public record SearchResponse(String query, List<SearchResult> results) {
}
