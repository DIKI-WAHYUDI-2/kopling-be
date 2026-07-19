package com.example.kopling_be.dto.orderitem;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * productId opsional (produk bisa saja sudah dihapus/berubah, snapshot yang dipakai).
 * subtotal opsional: kalau tidak dikirim, dihitung otomatis = priceSnapshot * quantity.
 */
public record OrderItemCreateRequest(
        @NotNull UUID orderId,
        UUID productId,
        @NotBlank @Size(max = 150) String productNameSnapshot,
        @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal priceSnapshot,
        @Positive Short quantity,
        @DecimalMin(value = "0.0", inclusive = true) BigDecimal subtotal
) {
}
