package com.example.games.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record ContentDescriptorsDto(
        @JsonProperty("ids") List<Integer> ids,
        @JsonProperty("notes") String notes
) {
    public ContentDescriptorsDto {
        ids = ids == null ? List.of() : List.copyOf(ids);
        notes = notes == null ? "" : notes;
    }
}
