package com.example.kopling_be.dto.sellerlocation;

import com.example.kopling_be.entity.SellerLocation;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO gabungan buat halaman Explore FE: lokasi (SellerLocation) + profil toko
 * (SellerProfile, diakses lewat SellerLocation.getSeller() -- shared PK jadi
 * satu query join cukup) + harga termurah dari produk aktif si seller.
 *
 * priceStart nullable -- kalau seller belum punya produk aktif sama sekali.
 */
public record SellerExploreResponse(
        UUID sellerId,
        String storeName,
        BigDecimal latitude,
        BigDecimal longitude,
        Boolean isOpen,
        BigDecimal ratingAvg,
        Integer ratingCount,
        BigDecimal priceStart,
        OffsetDateTime updatedAt
) {
    public static SellerExploreResponse from(SellerLocation l, BigDecimal priceStart) {
        return new SellerExploreResponse(
                l.getSellerId(),
                l.getSeller().getStoreName(),
                l.getLatitude(),
                l.getLongitude(),
                l.getSeller().getIsOpen(),
                l.getSeller().getRatingAvg(),
                l.getSeller().getRatingCount(),
                priceStart,
                l.getUpdatedAt()
        );
    }
}
