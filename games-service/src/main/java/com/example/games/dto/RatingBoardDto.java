package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RatingBoardDto(
        @JsonProperty("rating") String rating,
        @JsonProperty("banned") String banned,
        @JsonProperty("descriptors") String descriptors,
        @JsonProperty("required_age") String requiredAge,
        @JsonProperty("use_age_gate") String useAgeGate,
        @JsonProperty("rating_generated") String ratingGenerated
) {
    public RatingBoardDto {
        rating = rating == null ? "" : rating;
        banned = banned == null ? "" : banned;
        descriptors = descriptors == null ? "" : descriptors;
        requiredAge = requiredAge == null ? "" : requiredAge;
        useAgeGate = useAgeGate == null ? "" : useAgeGate;
        ratingGenerated = ratingGenerated == null ? "" : ratingGenerated;
    }
}
