package com.example.socialplatform.dto.comment;

import java.time.LocalDateTime;

public record CommentResponse(
        long commentId,
        long userId,
        long postId,
        String userName,
        String content,
        LocalDateTime createdAt
) {
}
