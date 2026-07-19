package com.example.kopling_be.dto.product;

import com.example.kopling_be.entity.Product;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        UUID sellerId,
        String name,
        String description,
        BigDecimal price,
        String photoUrl,
        String category,
        Boolean isAvailable,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(), p.getSeller().getId(), p.getName(), p.getDescription(),
                p.getPrice(), p.getPhotoUrl(), p.getCategory(), p.getIsAvailable(),
                p.getCreatedAt(), p.getUpdatedAt()
        );
    }
}
