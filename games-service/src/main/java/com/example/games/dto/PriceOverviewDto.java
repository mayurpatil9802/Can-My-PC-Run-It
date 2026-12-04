package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PriceOverviewDto(
        @JsonProperty("final") Integer finalPrice,
        @JsonProperty("initial") Integer initialPrice,
        @JsonProperty("currency") String currency,
        @JsonProperty("final_formatted") String finalFormatted,
        @JsonProperty("discount_percent") Integer discountPercent,
        @JsonProperty("initial_formatted") String initialFormatted
) {
    public PriceOverviewDto {
        finalPrice = finalPrice == null ? 0 : finalPrice;
        initialPrice = initialPrice == null ? 0 : initialPrice;
        currency = currency == null ? "" : currency;
        finalFormatted = finalFormatted == null ? "" : finalFormatted;
        discountPercent = discountPercent == null ? 0 : discountPercent;
        initialFormatted = initialFormatted == null ? "" : initialFormatted;
    }
}
