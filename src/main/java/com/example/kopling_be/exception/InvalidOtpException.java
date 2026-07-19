package com.example.kopling_be.exception;

/**
 * Dilempar untuk semua kasus "OTP tidak valid untuk diproses saat ini":
 * belum pernah request OTP, kode salah, sudah kadaluarsa, atau percobaan sudah habis.
 * Beda dengan ResourceNotFoundException (404) karena ini bukan soal resource nggak ada,
 * tapi soal state/business rule OTP yang dilanggar (400 Bad Request).
 */
public class InvalidOtpException extends RuntimeException {
    public InvalidOtpException(String message) {
        super(message);
    }
}
