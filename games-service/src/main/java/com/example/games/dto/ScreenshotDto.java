package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ScreenshotDto(
        @JsonProperty("id") Integer id,
        @JsonProperty("path_thumbnail") String pathThumbnail,
        @JsonProperty("path_full") String pathFull
) {
    public ScreenshotDto {
        id = id == null ? 0 : id;
        pathThumbnail = pathThumbnail == null ? "" : pathThumbnail;
        pathFull = pathFull == null ? "" : pathFull;
    }
}
