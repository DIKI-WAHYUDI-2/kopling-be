package com.example.kopling_be.dto.auth;

import java.time.OffsetDateTime;

/**
 * expiresAt & remainingAttempts hanya terisi kalau status == OTP_SENT, selain itu null.
 */
public record RegistrationStatusResponse(
        String email,
        RegistrationStatus status,
        OffsetDateTime expiresAt,
        Integer remainingAttempts
) {
}
