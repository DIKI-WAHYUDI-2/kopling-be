package com.example.kopling_be.entity.enums;

/**
 * Nilai sudah dicek dari DB:
 *   SELECT unnest(enum_range(NULL::payment_status));
 * -> pending, paid, failed, expired
 *
 * Nama konstanta sengaja dibuat lowercase (menyalahi konvensi Java UPPER_CASE)
 * supaya sama persis dengan label enum Postgres, karena dipetakan native
 * lewat @JdbcTypeCode(SqlTypes.NAMED_ENUM) di entity.
 */
public enum PaymentStatus {
    pending,
    paid,
    failed,
    expired
}
