package com.example.kopling_be.dto.sellerlocation;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

/**
 * Partial update: field yang null diabaikan (tidak diubah).
 * sellerId tidak ada di sini karena itu PK/identity resource-nya sendiri (path variable).
 */
public record SellerLocationUpdateRequest(
        @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0") BigDecimal latitude,
        @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0") BigDecimal longitude
) {
}
