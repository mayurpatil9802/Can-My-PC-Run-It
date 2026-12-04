package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReleaseDateDto(
        @JsonProperty("date") String date,
        @JsonProperty("coming_soon") Boolean comingSoon
) {
    public ReleaseDateDto {
        date = date == null ? "" : date;
        comingSoon = comingSoon != null && comingSoon;
    }
}
