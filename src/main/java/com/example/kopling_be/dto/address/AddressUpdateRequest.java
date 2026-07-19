package com.example.kopling_be.dto.address;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Partial update: field yang null diabaikan (tidak diubah).
 * userId sengaja tidak bisa diubah lewat sini (address selalu ikut pemilik awal).
 */
public record AddressUpdateRequest(
        @Size(max = 50) String label,
        String addressText,
        @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0") BigDecimal latitude,
        @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0") BigDecimal longitude,
        Boolean isDefault
) {
}
