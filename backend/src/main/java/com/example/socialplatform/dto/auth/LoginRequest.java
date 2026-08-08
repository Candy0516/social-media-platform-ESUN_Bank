package com.example.socialplatform.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "手機號碼不可為空")
        @Pattern(regexp = "^[0-9+() -]{8,24}$", message = "手機號碼格式錯誤")
        String phone,

        @NotBlank(message = "密碼不可為空")
        @Size(max = 72, message = "密碼格式錯誤")
        String password
) {
}
