package com.example.kopling_be.dto.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductUpdateRequest(
        @Size(max = 150) String name,
        String description,
        @DecimalMin(value = "0.0", inclusive = true) BigDecimal price,
        String photoUrl,
        @Size(max = 50) String category,
        Boolean isAvailable
) {
}
