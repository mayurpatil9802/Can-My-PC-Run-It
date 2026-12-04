package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PackageSubDto(
        @JsonProperty("packageid") Integer packageid,
        @JsonProperty("option_text") String optionText,
        @JsonProperty("is_free_license") Boolean isFreeLicense,
        @JsonProperty("percent_savings") Integer percentSavings,
        @JsonProperty("price_in_cents_with_discount") Integer priceInCentsWithDiscount
) {
    public PackageSubDto {
        packageid = packageid == null ? 0 : packageid;
        optionText = optionText == null ? "" : optionText;
        isFreeLicense = isFreeLicense != null && isFreeLicense;
        percentSavings = percentSavings == null ? 0 : percentSavings;
        priceInCentsWithDiscount = priceInCentsWithDiscount == null ? 0 : priceInCentsWithDiscount;
    }
}
