package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public record GameDetailDto(
        @JsonProperty("type") String type,
        @JsonProperty("steam_appid") Long steamAppid,
        @JsonProperty("name") String name,
        @JsonProperty("header_image") String headerImage,
        @JsonProperty("background") String background,
        @JsonProperty("background_raw") String backgroundRaw,
        @JsonProperty("release_date") ReleaseDateDto releaseDate,
        @JsonProperty("required_age") Integer requiredAge,
        @JsonProperty("short_description") String shortDescription,
        @JsonProperty("about_the_game") String aboutTheGame,
        @JsonProperty("detailed_description") String detailedDescription,
        @JsonProperty("pc_requirements") RequirementDto pcRequirements,
        @JsonProperty("mac_requirements") RequirementDto macRequirements,
        @JsonProperty("linux_requirements") RequirementDto linuxRequirements,
        @JsonProperty("screenshots") List<ScreenshotDto> screenshots,
        @JsonProperty("developers") List<String> developers,
        @JsonProperty("publishers") List<String> publishers,
        @JsonProperty("website") String website,
        @JsonProperty("support_info") SupportInfoDto supportInfo,
        @JsonProperty("categories") List<GenreDto> categories,
        @JsonProperty("content_descriptors") ContentDescriptorsDto contentDescriptors,
        @JsonProperty("packages") List<Integer> packages,
        @JsonProperty("package_groups") List<PackageGroupDto> packageGroups,
        @JsonProperty("ratings") Map<String, RatingBoardDto> ratings,
        @JsonProperty("recommendations") RecommendationsDto recommendations,
        @JsonProperty("supported_languages") String supportedLanguages,
        @JsonProperty("is_free") Boolean isFree,
        @JsonProperty("price_overview") PriceOverviewDto priceOverview,
        @JsonProperty("genres") List<GenreDto> genres,
        @JsonProperty("metacritic") MetacriticDto metacritic,
        @JsonProperty("platforms") PlatformsDto platforms,
        @JsonProperty("live_compat") LiveCompatDto liveCompat
) {
    public GameDetailDto {
        type = type == null ? "game" : type;
        steamAppid = steamAppid == null ? 0L : steamAppid;
        name = name == null ? "" : name;
        headerImage = headerImage == null ? "" : headerImage;
        background = background == null ? "" : background;
        backgroundRaw = backgroundRaw == null ? "" : backgroundRaw;
        releaseDate = releaseDate == null ? new ReleaseDateDto("", false) : releaseDate;
        requiredAge = requiredAge == null ? 0 : requiredAge;
        shortDescription = shortDescription == null ? "" : shortDescription;
        aboutTheGame = aboutTheGame == null ? "" : aboutTheGame;
        detailedDescription = detailedDescription == null ? "" : detailedDescription;
        pcRequirements = pcRequirements == null ? new RequirementDto("", "") : pcRequirements;
        macRequirements = macRequirements == null ? new RequirementDto("", "") : macRequirements;
        linuxRequirements = linuxRequirements == null ? new RequirementDto("", "") : linuxRequirements;
        screenshots = screenshots == null ? List.of() : List.copyOf(screenshots);
        developers = developers == null ? List.of() : List.copyOf(developers);
        publishers = publishers == null ? List.of() : List.copyOf(publishers);
        website = website == null ? "" : website;
        supportInfo = supportInfo == null ? new SupportInfoDto("", "") : supportInfo;
        categories = categories == null ? List.of() : List.copyOf(categories);
        contentDescriptors = contentDescriptors == null ? new ContentDescriptorsDto(List.of(), "") : contentDescriptors;
        packages = packages == null ? List.of() : List.copyOf(packages);
        packageGroups = packageGroups == null ? List.of() : List.copyOf(packageGroups);
        ratings = ratings == null ? Map.of() : Map.copyOf(ratings);
        recommendations = recommendations == null ? new RecommendationsDto(0) : recommendations;
        supportedLanguages = supportedLanguages == null ? "" : supportedLanguages;
        isFree = isFree != null && isFree;
        priceOverview = priceOverview == null ? null : priceOverview;
        genres = genres == null ? List.of() : List.copyOf(genres);
        metacritic = metacritic == null ? null : metacritic;
        platforms = platforms == null ? new PlatformsDto(false, false, false) : platforms;
        liveCompat = liveCompat == null ? null : liveCompat;
    }
}
