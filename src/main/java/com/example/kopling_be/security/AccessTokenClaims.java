package com.example.kopling_be.security;

import com.example.kopling_be.entity.enums.UserRole;

import java.util.UUID;

/**
 * Hasil parsing access token yang sudah tervalidasi. Dipakai oleh
 * JwtAuthenticationFilter buat isi SecurityContext, jangan expose Claims
 * mentah dari jjwt ke layer lain.
 */
public record AccessTokenClaims(UUID userId, UserRole role) {
}
