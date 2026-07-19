package com.example.kopling_be.dto.favorite;

import com.example.kopling_be.entity.Favorite;

import java.time.OffsetDateTime;
import java.util.UUID;

public record FavoriteResponse(
        UUID id,
        UUID buyerId,
        UUID sellerId,
        String sellerStoreName,
        OffsetDateTime createdAt
) {
    public static FavoriteResponse from(Favorite f) {
        return new FavoriteResponse(
                f.getId(),
                f.getBuyer().getId(),
                f.getSeller().getId(), f.getSeller().getStoreName(),
                f.getCreatedAt()
        );
    }
}
