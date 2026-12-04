package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record GameListItemDto(
        @JsonProperty("steam_appid") Long steamAppid,
        @JsonProperty("name") String name,
        @JsonProperty("header_image") String headerImage,
        @JsonProperty("is_free") Boolean isFree,
        @JsonProperty("price_overview") PriceOverviewDto priceOverview,
        @JsonProperty("genres") List<GenreDto> genres,
        @JsonProperty("metacritic") MetacriticDto metacritic,
        @JsonProperty("platforms") PlatformsDto platforms,
        @JsonProperty("live_compat") LiveCompatDto liveCompat
) {
    public GameListItemDto {
        steamAppid = steamAppid == null ? 0L : steamAppid;
        name = name == null ? "" : name;
        headerImage = headerImage == null ? "" : headerImage;
        isFree = isFree != null && isFree;
        priceOverview = priceOverview == null ? null : priceOverview;
        genres = genres == null ? List.of() : List.copyOf(genres);
        metacritic = metacritic == null ? null : metacritic;
        platforms = platforms == null ? new PlatformsDto(false, false, false) : platforms;
        liveCompat = liveCompat == null ? null : liveCompat;
    }
}
