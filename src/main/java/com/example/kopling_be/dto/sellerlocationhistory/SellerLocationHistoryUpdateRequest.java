package com.example.kopling_be.dto.sellerlocationhistory;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Partial update: field yang null diabaikan (tidak diubah).
 * sellerId sengaja tidak bisa diubah (history selalu ikut seller awal).
 * Catatan: tabel ini pada dasarnya log posisi historis (append-only), jadi
 * update biasanya cuma dipakai buat koreksi data yang salah input, bukan alur normal.
 */
public record SellerLocationHistoryUpdateRequest(
        @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0") BigDecimal latitude,
        @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0") BigDecimal longitude,
        OffsetDateTime recordedAt
) {
}
