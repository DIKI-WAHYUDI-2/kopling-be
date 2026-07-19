package com.example.kopling_be.dto.seller;

import jakarta.validation.constraints.Size;

public record SellerProfileUpdateRequest(
        @Size(max = 150) String storeName,
        String description,
        String photoUrl,
        Boolean isOpen,
        Boolean bisaAntar,
        Boolean bisaJemput
) {
}
