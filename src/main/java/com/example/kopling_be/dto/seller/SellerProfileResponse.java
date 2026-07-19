package com.example.kopling_be.dto.seller;

import com.example.kopling_be.entity.SellerProfile;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record SellerProfileResponse(
        UUID id,
        UUID userId,
        String storeName,
        String description,
        String photoUrl,
        Boolean isOpen,
        Boolean bisaAntar,
        Boolean bisaJemput,
        BigDecimal ratingAvg,
        Integer ratingCount,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static SellerProfileResponse from(SellerProfile s) {
        return new SellerProfileResponse(
                s.getId(), s.getUser().getId(), s.getStoreName(), s.getDescription(),
                s.getPhotoUrl(), s.getIsOpen(), s.getBisaAntar(), s.getBisaJemput(),
                s.getRatingAvg(), s.getRatingCount(), s.getCreatedAt(), s.getUpdatedAt()
        );
    }
}
