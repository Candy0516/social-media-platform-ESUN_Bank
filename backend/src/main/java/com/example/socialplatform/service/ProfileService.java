package com.example.socialplatform.service;

import com.example.socialplatform.common.exception.ApiException;
import com.example.socialplatform.common.util.InputSanitizer;
import com.example.socialplatform.dto.profile.ProfileResponse;
import com.example.socialplatform.dto.profile.UpdateProfileRequest;
import com.example.socialplatform.model.UserAccount;
import com.example.socialplatform.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    private final UserRepository userRepository;
    private final InputSanitizer sanitizer;

    public ProfileService(UserRepository userRepository, InputSanitizer sanitizer) {
        this.userRepository = userRepository;
        this.sanitizer = sanitizer;
    }

    @Transactional(readOnly = true)
    public ProfileResponse get(long userId) {
        return toResponse(requireUser(userId));
    }

    @Transactional
    public ProfileResponse update(long userId, UpdateProfileRequest request) {
        String userName = sanitizer.requiredPlainText(request.userName(), "使用者名稱");
        String email = sanitizer.optionalEmail(request.email());
        String coverImage = sanitizer.optionalHttpUrl(request.coverImage(), "封面圖片");
        String biography = sanitizer.optionalPlainText(request.biography());

        requireUser(userId);
        userRepository.updateProfile(userId, userName, email, coverImage, biography);
        return get(userId);
    }

    private UserAccount requireUser(long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("找不到使用者"));
    }

    private ProfileResponse toResponse(UserAccount user) {
        return new ProfileResponse(
                user.userId(),
                user.phone(),
                user.userName(),
                user.email(),
                user.coverImage(),
                user.biography()
        );
    }
}
