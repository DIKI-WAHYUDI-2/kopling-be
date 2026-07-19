package com.example.kopling_be.service;

public interface FonnteService {
    /**
     * Kirim kode OTP ke nomor WhatsApp lewat Fonnte.
     * @throws RuntimeException kalau Fonnte gagal/menolak (network error, token invalid, quota habis, dll).
     */
    void sendOtp(String phoneNumber, String otpCode);
}
