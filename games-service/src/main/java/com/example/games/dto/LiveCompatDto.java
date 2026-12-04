package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LiveCompatDto(
        @JsonProperty("status") String status,
        @JsonProperty("reason") String reason
) {
    public LiveCompatDto {
        status = status == null ? "unknown" : status;
        reason = reason == null ? "" : reason;
    }
}
