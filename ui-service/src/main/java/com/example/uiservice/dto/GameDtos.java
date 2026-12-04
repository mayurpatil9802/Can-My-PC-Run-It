package com.example.uiservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public final class GameDtos {

    private GameDtos() {
    }

    public record PriceOverview(
            @JsonProperty("final") Integer finalPrice,
            @JsonProperty("final_formatted") String finalFormatted,
            String currency,
            @JsonProperty("discount_percent") Integer discountPercent) {
    }

    public record Genre(@JsonProperty("id") String id, @JsonProperty("description") String description) {
    }

    public record Metacritic(Integer score, String url) {
    }

    public record Platforms(boolean windows, boolean mac, boolean linux) {
    }

    public record CatalogItem(
            @JsonProperty("steam_appid") Long steamAppid,
            String name,
            @JsonProperty("header_image") String headerImage,
            @JsonProperty("is_free") Boolean isFree,
            @JsonProperty("price_overview") PriceOverview priceOverview,
            List<Genre> genres,
            Metacritic metacritic,
            Platforms platforms) {
    }

    public record CatalogResponse(List<CatalogItem> games, long total, int page, int size) {
    }

    public record ReleaseDate(String date, @JsonProperty("coming_soon") Boolean comingSoon) {
    }

    public record PcRequirements(String minimum, String recommended) {
    }

    public record MacRequirements(String minimum) {
    }

    public record LinuxRequirements(String minimum) {
    }

    public record Screenshot(Long id, @JsonProperty("path_thumbnail") String pathThumbnail, @JsonProperty("path_full") String pathFull) {
    }

    public record Sub(
            Long packageid,
            @JsonProperty("option_text") String optionText,
            @JsonProperty("is_free_license") Boolean isFreeLicense,
            @JsonProperty("percent_savings") Integer percentSavings,
            @JsonProperty("price_in_cents_with_discount") Integer priceInCentsWithDiscount) {
    }

    public record PackageGroup(String name, String title, @JsonProperty("selection_text") String selectionText, List<Sub> subs) {
    }

    public record ContentDescriptors(List<Integer> ids, String notes) {
    }

    public record SupportInfo(String url, String email) {
    }

    public record GameDetail(
            String type,
            @JsonProperty("steam_appid") Long steamAppid,
            String name,
            @JsonProperty("required_age") Integer requiredAge,
            @JsonProperty("is_free") Boolean isFree,
            @JsonProperty("detailed_description") String detailedDescription,
            @JsonProperty("about_the_game") String aboutTheGame,
            @JsonProperty("short_description") String shortDescription,
            @JsonProperty("supported_languages") String supportedLanguages,
            @JsonProperty("header_image") String headerImage,
            String website,
            @JsonProperty("pc_requirements") PcRequirements pcRequirements,
            @JsonProperty("mac_requirements") MacRequirements macRequirements,
            @JsonProperty("linux_requirements") LinuxRequirements linuxRequirements,
            List<String> developers,
            List<String> publishers,
            @JsonProperty("price_overview") PriceOverview priceOverview,
            List<Genre> genres,
            List<Screenshot> screenshots,
            @JsonProperty("release_date") ReleaseDate releaseDate,
            Metacritic metacritic,
            Platforms platforms,
            List<Genre> categories,
            @JsonProperty("content_descriptors") ContentDescriptors contentDescriptors,
            List<Integer> packages,
            @JsonProperty("package_groups") List<PackageGroup> packageGroups,
            Map<String, Object> ratings,
            Recommendations recommendations,
            String background,
            @JsonProperty("background_raw") String backgroundRaw) {
    }

    public record Recommendations(Integer total) {
    }
}
