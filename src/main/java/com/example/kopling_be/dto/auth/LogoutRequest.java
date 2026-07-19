package com.example.kopling_be.dto.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * Logout satu sesi = revoke satu refresh token spesifik (bukan semua device
 * user ini). Access token yang mungkin masih dipegang client tidak perlu
 * (dan tidak bisa) di-invalidate di sini -- dia tetap "valid" sampai
 * expired sendiri (lihat catatan umur pendek di JwtService), tapi begitu
 * expired client wajib pakai refresh dan itu akan gagal karena token ini
 * sudah revoked.
 */
public record LogoutRequest(
        @NotBlank String refreshToken
) {
}
