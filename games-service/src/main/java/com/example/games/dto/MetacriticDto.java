package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MetacriticDto(
        @JsonProperty("score") Integer score,
        @JsonProperty("url") String url
) {
    public MetacriticDto {
        score = score == null ? 0 : score;
        url = url == null ? "" : url;
    }
}
