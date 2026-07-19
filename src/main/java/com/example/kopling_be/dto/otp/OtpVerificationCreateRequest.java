package com.example.kopling_be.dto.otp;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

/**
 * otpCodeHash diasumsikan sudah di-hash oleh caller sebelum masuk sini (endpoint ini
 * cuma persistence layer, bukan yang generate/hash kode OTP-nya).
 * expiresAt opsional: kalau tidak dikirim, default expiresAt = now + 5 menit.
 * isVerified & attemptCount sengaja tidak ada di sini, selalu mulai dari false / 0.
 */
public record OtpVerificationCreateRequest(
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 255) String otpCodeHash,
        OffsetDateTime expiresAt
) {
}
