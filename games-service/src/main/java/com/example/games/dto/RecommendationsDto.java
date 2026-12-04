package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RecommendationsDto(
        @JsonProperty("total") Integer total
) {
    public RecommendationsDto {
        total = total == null ? 0 : total;
    }
}
