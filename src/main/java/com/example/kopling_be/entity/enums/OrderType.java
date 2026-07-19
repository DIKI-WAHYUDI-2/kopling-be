package com.example.kopling_be.entity.enums;

/**
 * Nilai sudah dicek dari DB:
 *   SELECT unnest(enum_range(NULL::order_type));
 * -> ambil_sendiri, delivery
 *
 * Nama konstanta lowercase supaya sama persis dengan label enum Postgres
 * (dipetakan native lewat @JdbcTypeCode(SqlTypes.NAMED_ENUM) di entity).
 */
public enum OrderType {
    ambil_sendiri,
    delivery
}
