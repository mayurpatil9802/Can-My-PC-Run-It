package com.example.userservice.dto;

import com.example.userservice.entity.UserAccount;

public record UserProfileResponse(Long id, String email, String displayName) {

    public static UserProfileResponse from(UserAccount account) {
        return new UserProfileResponse(account.getId(), account.getEmail(), account.getDisplayName());
    }
}
