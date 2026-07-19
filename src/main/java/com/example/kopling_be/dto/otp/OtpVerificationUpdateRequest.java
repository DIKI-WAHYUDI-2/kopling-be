package com.example.kopling_be.dto.otp;

import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

/**
 * Partial update: field yang null diabaikan (tidak diubah).
 * email sengaja tidak bisa diubah lewat sini (kalau emailnya beda, mestinya
 * bikin record OTP baru, bukan edit yang lama).
 */
public record OtpVerificationUpdateRequest(
        @Size(max = 255) String otpCodeHash,
        OffsetDateTime expiresAt,
        Boolean isVerified,
        Short attemptCount
) {
}
