package com.example.socialplatform.model;

import java.time.LocalDateTime;

public record UserAccount(
        long userId,
        String phone,
        String userName,
        String email,
        String passwordHash,
        String coverImage,
        String biography,
        LocalDateTime createdAt
) {
}
