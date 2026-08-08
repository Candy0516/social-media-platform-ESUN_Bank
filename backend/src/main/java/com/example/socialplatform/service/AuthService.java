package com.example.socialplatform.service;

import com.example.socialplatform.common.exception.ApiException;
import com.example.socialplatform.common.util.InputSanitizer;
import com.example.socialplatform.dto.auth.AuthResponse;
import com.example.socialplatform.dto.auth.LoginRequest;
import com.example.socialplatform.dto.auth.RegisterRequest;
import com.example.socialplatform.model.UserAccount;
import com.example.socialplatform.repository.UserRepository;
import com.example.socialplatform.security.JwtTokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final InputSanitizer sanitizer;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            InputSanitizer sanitizer
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.sanitizer = sanitizer;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String phone = normalizePhone(request.phone());
        if (userRepository.findByPhone(phone).isPresent()) {
            throw ApiException.conflict("此手機號碼已註冊");
        }

        String userName = sanitizer.requiredPlainText(request.userName(), "使用者名稱");
        String email = sanitizer.optionalEmail(request.email());
        String coverImage = sanitizer.optionalHttpUrl(request.coverImage(), "封面圖片");
        String biography = sanitizer.optionalPlainText(request.biography());
        String passwordHash = passwordEncoder.encode(request.password());

        userRepository.create(phone, userName, email, passwordHash, coverImage, biography);
        UserAccount user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new IllegalStateException("建立使用者後無法讀取資料"));
        return jwtTokenService.issue(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String phone = normalizePhone(request.phone());
        UserAccount user = userRepository.findByPhone(phone)
                .orElseThrow(() -> ApiException.unauthorized("手機號碼或密碼錯誤"));

        if (!passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw ApiException.unauthorized("手機號碼或密碼錯誤");
        }
        return jwtTokenService.issue(user);
    }

    private String normalizePhone(String rawPhone) {
        String normalized = rawPhone.replaceAll("[\\s()\\-]", "").trim();
        if (!normalized.matches("^\\+?[0-9]{8,15}$")) {
            throw ApiException.badRequest("手機號碼格式錯誤");
        }
        return normalized.toLowerCase(Locale.ROOT);
    }
}
