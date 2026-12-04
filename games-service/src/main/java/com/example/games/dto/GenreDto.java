package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GenreDto(
        @JsonProperty("id") String id,
        @JsonProperty("description") String description
) {
    public GenreDto {
        id = id == null ? "" : id;
        description = description == null ? "" : description;
    }
}
