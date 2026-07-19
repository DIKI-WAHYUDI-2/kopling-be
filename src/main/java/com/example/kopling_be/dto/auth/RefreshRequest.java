package com.example.kopling_be.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
        @NotBlank String refreshToken,

        // Opsional: kalau device pindah/berubah info sejak sesi lama terbit,
        // FE boleh kirim ulang. Null -> pertahankan nilai lama (lihat
        // RefreshTokenService.rotate).
        String deviceId,
        String deviceInfo
) {
}
