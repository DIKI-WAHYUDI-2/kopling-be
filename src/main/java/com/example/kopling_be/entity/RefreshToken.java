package com.example.kopling_be.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Sesi login berbasis refresh token. Satu baris = satu sesi aktif di satu device.
 *
 * Token asli TIDAK disimpan di sini, cuma hash-nya (SHA-256) — sama seperti
 * pola OtpVerification.otpCodeHash. Kalau tabel ini bocor, refresh token asli
 * tetap tidak bisa direkonstruksi.
 *
 * Rotasi: setiap kali dipakai di /auth/refresh, baris ini di-revoke dan
 * replacedBy diisi UUID baris pengganti. Kalau ada yang mencoba pakai baris
 * yang revokedAt-nya sudah terisi, itu indikasi token dicuri/dipakai dobel
 * (reuse detection) -> semua sesi user tsb di-revoke oleh service layer.
 */
@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "token_hash", nullable = false, unique = true, length = 255)
    private String tokenHash;

    // Diisi FE: UUID yang digenerate sekali per instalasi app, disimpan di
    // secure storage. Dipakai buat identifikasi "device mana ini" di daftar
    // sesi aktif, bukan buat validasi keamanan.
    @Column(name = "device_id", length = 255)
    private String deviceId;

    @Column(name = "device_info", length = 255)
    private String deviceInfo;

    @Column(name = "issued_at", nullable = false, updatable = false)
    private OffsetDateTime issuedAt;

    @Column(name = "expires_at", nullable = false)
    private OffsetDateTime expiresAt;

    @Column(name = "revoked_at")
    private OffsetDateTime revokedAt;

    @Column(name = "replaced_by")
    private UUID replacedBy;

    @PrePersist
    protected void onCreate() {
        if (this.issuedAt == null) {
            this.issuedAt = OffsetDateTime.now();
        }
    }

    @Transient
    public boolean isActive() {
        return revokedAt == null && expiresAt.isAfter(OffsetDateTime.now());
    }
}
