package com.example.kopling_be.security;

import com.example.kopling_be.entity.User;
import com.example.kopling_be.entity.enums.UserRole;
import com.example.kopling_be.exception.InvalidTokenException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

/**
 * Bertanggung jawab murni buat generate & validasi ACCESS token (JWT).
 * Refresh token TIDAK lewat sini -- refresh token itu random opaque string
 * yang disimpan (hash-nya) di tabel refresh_tokens, ditangani RefreshTokenService.
 *
 * Kenapa access token dibikin pendek umurnya (lihat jwt.access-token-expiration-minutes):
 * karena validasinya cuma cek signature + exp, TIDAK query DB. Itu artinya
 * kalau user di-nonaktifkan admin atau sesi di-revoke, access token yang
 * sudah terlanjur terbit tetap dianggap "valid" oleh filter sampai dia
 * expired sendiri. Durasi pendek membatasi window itu.
 */
@Component
@Slf4j
public class JwtService {

    private static final String CLAIM_ROLE = "role";

    private final SecretKey signingKey;
    private final long accessTokenExpirationMinutes;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiration-minutes}") long accessTokenExpirationMinutes) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessTokenExpirationMinutes = accessTokenExpirationMinutes;
    }

    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plus(accessTokenExpirationMinutes, ChronoUnit.MINUTES);

        return Jwts.builder()
                .subject(user.getId().toString())
                .claim(CLAIM_ROLE, user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Validasi signature + expiry, lalu ekstrak claims yang relevan.
     * @throws InvalidTokenException kalau token expired, signature tidak cocok,
     *         atau format/claim-nya rusak.
     */
    public AccessTokenClaims parseAndValidate(String token) {
        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException ex) {
            throw new InvalidTokenException("Access token sudah kadaluarsa");
        } catch (JwtException | IllegalArgumentException ex) {
            // Menutupi semua kasus lain dari jjwt (signature tidak cocok, format
            // rusak, dll) di balik satu pesan generik -- jangan bocorkan detail
            // internal parsing JWT ke client.
            log.debug("Access token tidak valid: {}", ex.getMessage());
            throw new InvalidTokenException("Access token tidak valid");
        }

        try {
            UUID userId = UUID.fromString(claims.getSubject());
            UserRole role = UserRole.valueOf(claims.get(CLAIM_ROLE, String.class));
            return new AccessTokenClaims(userId, role);
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new InvalidTokenException("Access token tidak valid");
        }
    }
}
