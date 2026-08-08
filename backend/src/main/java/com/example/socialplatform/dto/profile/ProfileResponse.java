package com.example.socialplatform.dto.profile;

public record ProfileResponse(
        long userId,
        String phone,
        String userName,
        String email,
        String coverImage,
        String biography
) {
}
