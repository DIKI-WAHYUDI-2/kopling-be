package com.example.kopling_be.dto.sellerlocation;

import com.example.kopling_be.entity.SellerLocation;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record SellerLocationResponse(
        UUID sellerId,
        String sellerStoreName,
        BigDecimal latitude,
        BigDecimal longitude,
        OffsetDateTime updatedAt
) {
    public static SellerLocationResponse from(SellerLocation l) {
        return new SellerLocationResponse(
                l.getSellerId(),
                l.getSeller().getStoreName(),
                l.getLatitude(),
                l.getLongitude(),
                l.getUpdatedAt()
        );
    }
}
