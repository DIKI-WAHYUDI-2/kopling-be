package com.example.kopling_be.dto.auth;

public record RefreshResponse(
        String accessToken,
        String refreshToken
) {
}
