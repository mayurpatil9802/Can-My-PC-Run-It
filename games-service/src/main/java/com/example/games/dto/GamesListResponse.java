package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record GamesListResponse(
        @JsonProperty("games") List<GameListItemDto> games,
        @JsonProperty("page") int page,
        @JsonProperty("size") int size,
        @JsonProperty("total_elements") long totalElements,
        @JsonProperty("total_pages") int totalPages
) {
    public GamesListResponse {
        games = games == null ? List.of() : List.copyOf(games);
    }
}
