package com.example.kopling_be.dto.auth;

import com.example.kopling_be.dto.user.UserResponse;

public record AuthRegisterResponse(
        UserResponse user,
        String accessToken,
        String refreshToken
) {
}
