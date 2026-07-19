package com.example.kopling_be.dto.auth;

import com.example.kopling_be.dto.user.UserResponse;

/**
 * isNewUser membedakan dua cabang setelah OTP terbukti benar:
 *  - true  -> email ini belum punya User. FE lanjut ke ProfileSetupPage,
 *             lalu panggil POST /api/auth/register untuk benar-benar
 *             membuat akun (di titik itu baru token diterbitkan).
 *             user/accessToken/refreshToken di sini semuanya null.
 *  - false -> email ini sudah terdaftar (termasuk skenario reinstall/device
 *             baru). Ini SECARA EFEKTIF proses login: token & data user
 *             langsung dikirim di response yang sama, FE langsung ke Home.
 */
public record OtpVerifyResponse(
        String email,
        boolean verified,
        String message,
        boolean isNewUser,
        UserResponse user,
        String accessToken,
        String refreshToken
) {
}
