package com.example.socialplatform.dto.auth;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInSeconds,
        UserSummary user
) {
}
