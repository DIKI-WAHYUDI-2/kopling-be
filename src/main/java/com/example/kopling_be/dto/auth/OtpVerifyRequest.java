package com.example.kopling_be.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OtpVerifyRequest(
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 4, max = 10) String otpCode,

        // Wajib dikirim FE: UUID yang digenerate sekali per instalasi app dan
        // disimpan di secure storage. Kalau email ini ternyata user lama,
        // tokennya langsung diterbitkan di response ini, dan sesi itu perlu
        // tertaut ke sebuah device sejak awal.
        @NotBlank @Size(max = 255) String deviceId,

        // Opsional, buat ditampilkan di daftar "sesi aktif" nanti (mis. "Xiaomi
        // Redmi Note 12, Android 14"). Boleh kosong, tidak dipakai buat validasi.
        @Size(max = 255) String deviceInfo
) {
}
