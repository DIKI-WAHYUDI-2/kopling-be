package com.example.kopling_be.dto.order;

import com.example.kopling_be.entity.enums.OrderStatus;
import com.example.kopling_be.entity.enums.OrderType;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Partial update: field yang null diabaikan (tidak diubah).
 * buyerId, sellerId, dan orderCode sengaja tidak bisa diubah lewat sini.
 */
public record OrderUpdateRequest(
        OrderStatus status,
        OrderType orderType,
        @DecimalMin(value = "0.0", inclusive = true) BigDecimal subtotal,
        @DecimalMin(value = "0.0", inclusive = true) BigDecimal serviceFee,
        @DecimalMin(value = "0.0", inclusive = true) BigDecimal total,
        String notes,
        UUID deliveryAddressId
) {
}
