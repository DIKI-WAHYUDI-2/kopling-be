package com.example.kopling_be.entity.enums;

/**
 * Harus sama persis (case-sensitive) dengan label enum "user_role" di Postgres.
 * Cek dengan: SELECT unnest(enum_range(NULL::user_role));
 */
public enum UserRole {
    BUYER,
    SELLER,
    ADMIN
}
