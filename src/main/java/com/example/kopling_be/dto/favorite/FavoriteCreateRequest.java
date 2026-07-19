package com.example.kopling_be.dto.favorite;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record FavoriteCreateRequest(
        @NotNull UUID buyerId,
        @NotNull UUID sellerId
) {
}
