package com.example.userservice.dto;

public record AuthResponse(String accessToken, String tokenType, long expiresIn, UserProfileResponse user) {
}
