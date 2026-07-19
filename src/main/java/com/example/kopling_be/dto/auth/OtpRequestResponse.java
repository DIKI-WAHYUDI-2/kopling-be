package com.example.kopling_be.dto.auth;

import java.time.OffsetDateTime;

public record OtpRequestResponse(
        String email,
        OffsetDateTime expiresAt,
        String message
) {
}
