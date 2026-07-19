package com.example.kopling_be.service;

import com.example.kopling_be.entity.User;
import com.example.kopling_be.security.IssuedTokens;

import java.util.UUID;

/**
 * Mengelola siklus hidup sesi login (access + refresh token).
 */
public interface RefreshTokenService {
    /**
     * Terbitkan sesi baru untuk user yang baru saja terbukti identitasnya
     * (lewat OTP). Dipanggil dari dua tempat: verifyOtp() untuk user lama,
     * dan register() untuk user baru yang baru saja dibuat.
     *
     * @param deviceId   UUID yang digenerate FE sekali per instalasi app,
     *                   dipakai buat identifikasi sesi ini device mana.
     * @param deviceInfo deskripsi device buat ditampilkan ke user (mis. daftar
     *                   "sesi aktif"), bukan buat validasi keamanan.
     */
    IssuedTokens issue(User user, String deviceId, String deviceInfo);

    /**
     * Tukar refresh token lama dengan sesi baru (access+refresh token baru),
     * lalu revoke refresh token lama (rotasi).
     *
     * @param deviceId/deviceInfo boleh null -> kalau null, pakai nilai yang
     *        tersimpan di sesi lama (device-nya dianggap sama).
     * @throws com.example.kopling_be.exception.InvalidTokenException kalau
     *         token tidak ditemukan, sudah expired, ATAU sudah pernah
     *         di-revoke sebelumnya (kasus terakhir ini otomatis memicu
     *         revokeAllForUser() -- reuse detection).
     */
    IssuedTokens rotate(String rawRefreshToken, String deviceId, String deviceInfo);

    /**
     * Revoke semua sesi aktif milik satu user. Dipanggil otomatis oleh
     * rotate() saat reuse terdeteksi, dan nanti dipakai juga untuk
     * "logout semua device" / saat akun di-nonaktifkan admin.
     */
    void revokeAllForUser(UUID userId);

    /**
     * Logout satu sesi: revoke satu refresh token spesifik berdasarkan raw
     * token yang dikirim client (bukan revokeAllForUser -- device lain tetap
     * login).
     *
     * Idempotent: kalau token ini sudah revoked sebelumnya (mis. double-tap
     * tombol logout, atau memang sudah dipakai buat rotasi di /auth/refresh),
     * tidak dianggap error dan TIDAK memicu reuse detection -- itu murni
     * urusan rotate(), bukan revoke() yang memang tujuannya mematikan sesi.
     *
     * @throws com.example.kopling_be.exception.InvalidTokenException kalau
     *         raw token tidak match hash manapun di database (token asing/
     *         salah format).
     */
    void revoke(String rawRefreshToken);
}
