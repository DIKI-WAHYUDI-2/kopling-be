package com.example.kopling_be.dto.orderitem;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Partial update: field yang null diabaikan (tidak diubah).
 * orderId sengaja tidak bisa diubah lewat sini (item selalu ikut order awal).
 * Kalau quantity/priceSnapshot berubah dan subtotal tidak dikirim eksplisit,
 * subtotal dihitung ulang otomatis = priceSnapshot * quantity.
 */
public record OrderItemUpdateRequest(
        UUID productId,
        @Size(max = 150) String productNameSnapshot,
        @DecimalMin(value = "0.0", inclusive = true) BigDecimal priceSnapshot,
        @Positive Short quantity,
        @DecimalMin(value = "0.0", inclusive = true) BigDecimal subtotal
) {
}
