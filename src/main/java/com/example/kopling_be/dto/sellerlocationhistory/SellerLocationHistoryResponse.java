package com.example.kopling_be.dto.sellerlocationhistory;

import com.example.kopling_be.entity.SellerLocationHistory;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record SellerLocationHistoryResponse(
        Long id,
        UUID sellerId,
        String sellerStoreName,
        BigDecimal latitude,
        BigDecimal longitude,
        OffsetDateTime recordedAt
) {
    public static SellerLocationHistoryResponse from(SellerLocationHistory h) {
        return new SellerLocationHistoryResponse(
                h.getId(),
                h.getSeller().getId(), h.getSeller().getStoreName(),
                h.getLatitude(),
                h.getLongitude(),
                h.getRecordedAt()
        );
    }
}
