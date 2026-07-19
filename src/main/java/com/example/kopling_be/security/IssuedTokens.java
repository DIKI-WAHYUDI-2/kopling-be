package com.example.kopling_be.security;

import java.time.OffsetDateTime;

/**
 * Hasil penerbitan sesi baru: access token (JWT) siap pakai + refresh token
 * MENTAH (belum di-hash) yang HANYA ada sesaat ini -- setelah dikirim ke
 * client, backend cuma menyimpan hash-nya. Kalau raw ini hilang di sisi
 * client, tidak ada cara recovery selain login ulang lewat OTP.
 */
public record IssuedTokens(
        String accessToken,
        String refreshToken,
        OffsetDateTime refreshTokenExpiresAt
) {
}
