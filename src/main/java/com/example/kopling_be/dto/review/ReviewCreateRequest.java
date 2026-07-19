package com.example.kopling_be.dto.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ReviewCreateRequest(
        @NotNull UUID orderId,
        @NotNull UUID buyerId,
        @NotNull UUID sellerId,
        @NotNull @Min(1) @Max(5) Short rating,
        String comment
) {
}
