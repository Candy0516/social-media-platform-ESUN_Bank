package com.example.socialplatform.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "手機號碼不可為空")
        @Pattern(regexp = "^[0-9+() -]{8,24}$", message = "手機號碼格式錯誤")
        String phone,

        @NotBlank(message = "使用者名稱不可為空")
        @Size(min = 2, max = 50, message = "使用者名稱需為 2 到 50 個字元")
        String userName,

        @Email(message = "Email 格式錯誤")
        @Size(max = 255, message = "Email 最多 255 個字元")
        String email,

        @NotBlank(message = "密碼不可為空")
        @Size(min = 8, max = 72, message = "密碼需為 8 到 72 個字元")
        String password,

        @Size(max = 500, message = "封面圖片網址最多 500 個字元")
        String coverImage,

        @Size(max = 500, message = "自我介紹最多 500 個字元")
        String biography
) {
}
