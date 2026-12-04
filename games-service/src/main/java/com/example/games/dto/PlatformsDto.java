package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PlatformsDto(
        @JsonProperty("windows") Boolean windows,
        @JsonProperty("mac") Boolean mac,
        @JsonProperty("linux") Boolean linux
) {
    public PlatformsDto {
        windows = windows != null && windows;
        mac = mac != null && mac;
        linux = linux != null && linux;
    }
}
