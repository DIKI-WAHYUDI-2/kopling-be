package com.example.kopling_be.service.impl;

import com.example.kopling_be.entity.RefreshToken;
import com.example.kopling_be.entity.User;
import com.example.kopling_be.exception.InvalidTokenException;
import com.example.kopling_be.repository.RefreshTokenRepository;
import com.example.kopling_be.security.IssuedTokens;
import com.example.kopling_be.security.JwtService;
import com.example.kopling_be.service.RefreshTokenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final long refreshTokenExpirationDays;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenServiceImpl(
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService,
            @Value("${jwt.refresh-token-expiration-days}") long refreshTokenExpirationDays) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.refreshTokenExpirationDays = refreshTokenExpirationDays;
    }

    @Override
    @Transactional
    public IssuedTokens issue(User user, String deviceId, String deviceInfo) {
        IssuedEntity issued = issueEntity(user, deviceId, deviceInfo);
        String accessToken = jwtService.generateAccessToken(user);
        return new IssuedTokens(accessToken, issued.rawToken(), issued.entity().getExpiresAt());
    }

    @Override
    @Transactional
    public IssuedTokens rotate(String rawRefreshToken, String deviceId, String deviceInfo) {
        RefreshToken current = refreshTokenRepository.findByTokenHash(hash(rawRefreshToken))
                .orElseThrow(() -> new InvalidTokenException("Refresh token tidak valid"));

        if (current.getRevokedAt() != null) {
            // Token ini sudah pernah di-revoke (dipakai sebelumnya lewat rotasi,
            // atau di-logout) tapi ada yang coba pakai lagi -> indikasi token
            // dicuri dan dipakai di tempat lain selain pemilik aslinya.
            // Mitigasi: matikan SEMUA sesi user ini, paksa login ulang di
            // semua device supaya token yang dicuri jadi tidak berguna.
            UUID userId = current.getUser().getId();
            log.warn("Refresh token reuse terdeteksi untuk user {}, revoke semua sesi", userId);
            revokeAllForUser(userId);
            throw new InvalidTokenException(
                    "Sesi ini terdeteksi dipakai ulang secara tidak wajar. " +
                            "Semua sesi telah diakhiri demi keamanan, silakan login ulang.");
        }

        if (current.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new InvalidTokenException("Refresh token sudah kadaluarsa, silakan login ulang");
        }

        User user = current.getUser();
        IssuedEntity issued = issueEntity(
                user,
                deviceId != null ? deviceId : current.getDeviceId(),
                deviceInfo != null ? deviceInfo : current.getDeviceInfo());

        current.setRevokedAt(OffsetDateTime.now());
        current.setReplacedBy(issued.entity().getId());
        refreshTokenRepository.save(current);

        String accessToken = jwtService.generateAccessToken(user);
        return new IssuedTokens(accessToken, issued.rawToken(), issued.entity().getExpiresAt());
    }

    @Override
    @Transactional
    public void revokeAllForUser(UUID userId) {
        List<RefreshToken> active = refreshTokenRepository.findAllByUser_IdAndRevokedAtIsNull(userId);
        OffsetDateTime now = OffsetDateTime.now();
        active.forEach(t -> t.setRevokedAt(now));
        refreshTokenRepository.saveAll(active);
    }

    @Override
    @Transactional
    public void revoke(String rawRefreshToken) {
        RefreshToken current = refreshTokenRepository.findByTokenHash(hash(rawRefreshToken))
                .orElseThrow(() -> new InvalidTokenException("Refresh token tidak valid"));

        // Idempotent: sengaja TIDAK memeriksa expiresAt maupun melempar kalau
        // sudah revoked sebelumnya -- logout tujuannya memang bikin token ini
        // tidak aktif, jadi "sudah tidak aktif" adalah sukses, bukan error.
        // Beda dengan rotate(), di sini revoked_at yang sudah terisi TIDAK
        // memicu revokeAllForUser (bukan reuse, cuma logout dobel).
        if (current.getRevokedAt() == null) {
            current.setRevokedAt(OffsetDateTime.now());
            refreshTokenRepository.save(current);
        }
    }

    private IssuedEntity issueEntity(User user, String deviceId, String deviceInfo) {
        String rawToken = generateRawToken();
        OffsetDateTime expiresAt = OffsetDateTime.now().plusDays(refreshTokenExpirationDays);

        RefreshToken entity = RefreshToken.builder()
                .user(user)
                .tokenHash(hash(rawToken))
                .deviceId(deviceId)
                .deviceInfo(deviceInfo)
                .expiresAt(expiresAt)
                .build();
        entity = refreshTokenRepository.save(entity);

        return new IssuedEntity(entity, rawToken);
    }

    /**
     * 32 byte random (256-bit) di-encode base64url -> string opaque, BUKAN JWT.
     * Refresh token sengaja bukan JWT: dia harus bisa dicabut sepihak dari
     * server (revocable), sesuatu yang tidak bisa dilakukan JWT stateless.
     */
    private String generateRawToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * SHA-256 biasa (bukan BCrypt seperti OTP). Ini beda kasus dari hashing
     * password/OTP: refresh token sudah random 256-bit sejak lahir (bukan
     * "rahasia" berentropi rendah yang manusia ketik), jadi tidak butuh
     * salt+slow-hash buat tahan brute force -- brute force 256-bit ruang
     * pencarian sudah mustahil terlepas dari kecepatan hash.
     */
    private String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 dijamin tersedia di semua JVM standar -- tidak akan terjadi.
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    private record IssuedEntity(RefreshToken entity, String rawToken) {
    }
}
