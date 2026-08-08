package com.example.socialplatform.dto.post;

import com.example.socialplatform.dto.comment.CommentResponse;

import java.time.LocalDateTime;
import java.util.List;

public record PostResponse(
        long postId,
        long userId,
        String userName,
        String content,
        String image,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<CommentResponse> comments
) {
}
