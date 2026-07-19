package com.example.kopling_be.dto.auth;

/**
 * Status registrasi buat satu email, dipakai app buat nentuin layar apa yang harus
 * ditampilkan begitu dibuka/di-resume (lihat GET /api/auth/registration-status).
 */
public enum RegistrationStatus {
    /** Belum pernah request OTP, atau OTP lama sudah expired & belum diverifikasi -> layar input email. */
    NO_OTP,
    /** OTP masih berlaku, belum diverifikasi -> layar input kode OTP. */
    OTP_SENT,
    /** OTP sudah verified, profil belum dilengkapi -> langsung layar isi nama+role. */
    VERIFIED_PENDING_PROFILE,
    /** Email ini sudah jadi user beneran -> arahkan ke layar login. */
    ALREADY_REGISTERED
}
