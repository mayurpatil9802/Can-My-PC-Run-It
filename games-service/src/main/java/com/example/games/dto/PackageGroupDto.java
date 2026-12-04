package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record PackageGroupDto(
        @JsonProperty("name") String name,
        @JsonProperty("title") String title,
        @JsonProperty("selection_text") String selectionText,
        @JsonProperty("subs") List<PackageSubDto> subs
) {
    public PackageGroupDto {
        name = name == null ? "" : name;
        title = title == null ? "" : title;
        selectionText = selectionText == null ? "" : selectionText;
        subs = subs == null ? List.of() : List.copyOf(subs);
    }
}
