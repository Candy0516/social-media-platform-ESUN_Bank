package com.example.socialplatform.dto.profile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "使用者名稱不可為空")
        @Size(min = 2, max = 50, message = "使用者名稱需為 2 到 50 個字元")
        String userName,

        @Email(message = "Email 格式錯誤")
        @Size(max = 255, message = "Email 最多 255 個字元")
        String email,

        @Size(max = 500, message = "封面圖片網址最多 500 個字元")
        String coverImage,

        @Size(max = 500, message = "自我介紹最多 500 個字元")
        String biography
) {
}
