package com.example.chatbot.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
        @NotBlank String query,
        @Valid UserPcSpecs pcSpecs
) {
}
