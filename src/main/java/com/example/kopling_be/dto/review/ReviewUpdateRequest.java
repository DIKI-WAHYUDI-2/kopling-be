package com.example.kopling_be.dto.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Partial update: field yang null diabaikan (tidak diubah).
 * orderId, buyerId, sellerId sengaja tidak bisa diubah lewat sini
 * (review selalu ikut order/buyer/seller awal).
 */
public record ReviewUpdateRequest(
        @Min(1) @Max(5) Short rating,
        String comment
) {
}
