package com.example.aigateway.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AiRequest(
        @NotBlank @Size(max = 12000) String prompt,
        @Pattern(regexp = "fast|main") String model,
        boolean jsonResponse
) {
}
