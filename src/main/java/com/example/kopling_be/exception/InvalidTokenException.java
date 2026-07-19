package com.example.kopling_be.exception;

/**
 * Dilempar untuk semua kasus token (access/refresh) tidak valid untuk
 * dipakai saat ini: signature tidak cocok, sudah kadaluarsa, sudah
 * di-revoke, atau formatnya rusak. Dipetakan ke 401 Unauthorized, beda
 * dengan InvalidOtpException (400) karena ini soal identitas si pemanggil,
 * bukan business rule biasa.
 */
public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException(String message) {
        super(message);
    }
}
