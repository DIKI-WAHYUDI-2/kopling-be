package com.example.kopling_be.dto.otp;

import com.example.kopling_be.entity.OtpVerification;

import java.time.OffsetDateTime;
import java.util.UUID;

public record OtpVerificationResponse(
        UUID id,
        String email,
        String otpCodeHash,
        OffsetDateTime expiresAt,
        Boolean isVerified,
        Short attemptCount,
        OffsetDateTime createdAt
) {
    public static OtpVerificationResponse from(OtpVerification o) {
        return new OtpVerificationResponse(
                o.getId(),
                o.getEmail(),
                o.getOtpCodeHash(),
                o.getExpiresAt(),
                o.getIsVerified(),
                o.getAttemptCount(),
                o.getCreatedAt()
        );
    }
}
