package com.example.kopling_be.dto.auth;

import com.example.kopling_be.entity.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Kirim setelah OTP terverifikasi & OtpVerifyResponse.isNewUser == true.
 * Sengaja dipisah dari UserCreateRequest (dto/user) walau field-nya mirip --
 * endpoint ini publik (dipanggil sebelum ada token) dan cuma bisa dipakai
 * kalau email-nya sudah lolos OTP, beda konteks dari UserController yang
 * nanti dikunci role ADMIN.
 */
public record AuthRegisterRequest(
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 100) String name,
        @NotNull UserRole role,
        @Size(max = 20) String phoneNumber,
        String avatarUrl,

        @NotBlank @Size(max = 255) String deviceId,
        @Size(max = 255) String deviceInfo
) {
}
