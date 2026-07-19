package com.example.kopling_be.service;

public interface EmailService {
    /**
     * Kirim kode OTP ke email lewat SMTP.
     * @throws RuntimeException kalau pengiriman gagal (koneksi SMTP, kredensial salah, dll).
     */
    void sendOtp(String email, String otpCode);
}
