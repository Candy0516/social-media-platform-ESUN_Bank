package com.example.socialplatform.model;

import java.time.LocalDateTime;

public record CommentRecord(
        long commentId,
        long userId,
        long postId,
        String userName,
        String content,
        LocalDateTime createdAt
) {
}
