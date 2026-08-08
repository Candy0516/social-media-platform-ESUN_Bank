package com.example.socialplatform.dto.auth;

public record UserSummary(
        long userId,
        String phone,
        String userName,
        String email,
        String coverImage,
        String biography
) {
}
