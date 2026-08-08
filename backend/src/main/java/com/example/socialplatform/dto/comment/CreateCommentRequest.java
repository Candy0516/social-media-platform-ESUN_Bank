package com.example.socialplatform.dto.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
        @NotBlank(message = "留言內容不可為空")
        @Size(max = 1000, message = "留言內容最多 1000 個字元")
        String content
) {
}
