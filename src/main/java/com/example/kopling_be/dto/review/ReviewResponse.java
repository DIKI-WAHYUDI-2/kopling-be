package com.example.kopling_be.dto.review;

import com.example.kopling_be.entity.Review;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ReviewResponse(
        UUID id,
        UUID orderId,
        String orderCode,
        UUID buyerId,
        String buyerName,
        UUID sellerId,
        String sellerStoreName,
        Short rating,
        String comment,
        OffsetDateTime createdAt
) {
    public static ReviewResponse from(Review r) {
        return new ReviewResponse(
                r.getId(),
                r.getOrder().getId(), r.getOrder().getOrderCode(),
                r.getBuyer().getId(), r.getBuyer().getName(),
                r.getSeller().getId(), r.getSeller().getStoreName(),
                r.getRating(),
                r.getComment(),
                r.getCreatedAt()
        );
    }
}
