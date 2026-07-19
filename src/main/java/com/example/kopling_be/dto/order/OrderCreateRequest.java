package com.example.kopling_be.dto.order;

import com.example.kopling_be.entity.enums.OrderType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderCreateRequest(
        @NotNull UUID buyerId,
        @NotNull UUID sellerId,
        OrderType orderType,
        @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal subtotal,
        @DecimalMin(value = "0.0", inclusive = true) BigDecimal serviceFee,
        String notes,
        UUID deliveryAddressId
) {
}
