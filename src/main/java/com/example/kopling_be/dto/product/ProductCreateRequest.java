package com.example.kopling_be.dto.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductCreateRequest(
        @NotNull UUID sellerId,
        @NotBlank @Size(max = 150) String name,
        String description,
        @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal price,
        String photoUrl,
        @Size(max = 50) String category,
        Boolean isAvailable
) {
}
