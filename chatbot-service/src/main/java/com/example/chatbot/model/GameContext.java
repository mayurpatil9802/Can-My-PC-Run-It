package com.example.chatbot.model;

public record GameContext(
        String gameName,
        String gameData,
        String compatibility,
        boolean webSearchRequired,
        String webSearchResults
) {
    public static GameContext notFound(String gameName) {
        return new GameContext(gameName, "", "", true, "");
    }

    public GameContext withWebSearchResults(String results) {
        return new GameContext(gameName, gameData, compatibility, false, results);
    }
}
