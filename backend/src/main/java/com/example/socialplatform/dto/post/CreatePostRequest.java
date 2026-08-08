package com.example.socialplatform.dto.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePostRequest(
        @NotBlank(message = "發文內容不可為空")
        @Size(max = 5000, message = "發文內容最多 5000 個字元")
        String content,

        @Size(max = 500, message = "圖片網址最多 500 個字元")
        String image
) {
}
