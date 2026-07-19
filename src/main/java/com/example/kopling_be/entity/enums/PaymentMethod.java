package com.example.kopling_be.entity.enums;

/**
 * Nilai sudah dicek dari DB:
 *   SELECT unnest(enum_range(NULL::payment_method));
 * -> tunai, m_banking, qris, e_wallet
 *
 * Nama konstanta sengaja dibuat lowercase (menyalahi konvensi Java UPPER_CASE)
 * supaya sama persis dengan label enum Postgres, karena dipetakan native
 * lewat @JdbcTypeCode(SqlTypes.NAMED_ENUM) di entity.
 */
public enum PaymentMethod {
    tunai,
    m_banking,
    qris,
    e_wallet
}
