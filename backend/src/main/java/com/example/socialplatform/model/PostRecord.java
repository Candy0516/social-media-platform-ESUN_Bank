package com.example.socialplatform.model;

import java.time.LocalDateTime;

public record PostRecord(
        long postId,
        long userId,
        String userName,
        String content,
        String image,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
