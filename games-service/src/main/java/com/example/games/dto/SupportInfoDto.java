package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SupportInfoDto(
        @JsonProperty("url") String url,
        @JsonProperty("email") String email
) {
    public SupportInfoDto {
        url = url == null ? "" : url;
        email = email == null ? "" : email;
    }
}
