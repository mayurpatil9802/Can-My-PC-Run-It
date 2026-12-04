package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RequirementDto(
        @JsonProperty("minimum") String minimum,
        @JsonProperty("recommended") String recommended
) {
    public RequirementDto {
        minimum = minimum == null ? "" : minimum;
        recommended = recommended == null ? "" : recommended;
    }
}
