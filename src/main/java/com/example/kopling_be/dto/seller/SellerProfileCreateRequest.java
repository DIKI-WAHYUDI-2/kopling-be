package com.example.kopling_be.dto.seller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record SellerProfileCreateRequest(
        @NotNull UUID userId,
        @NotBlank @Size(max = 150) String storeName,
        String description,
        String photoUrl,
        Boolean bisaAntar,
        Boolean bisaJemput
) {
}
