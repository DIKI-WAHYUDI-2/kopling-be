package com.example.kopling_be.dto.address;

import com.example.kopling_be.entity.Address;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AddressResponse(
        UUID id,
        UUID userId,
        String label,
        String addressText,
        BigDecimal latitude,
        BigDecimal longitude,
        Boolean isDefault,
        OffsetDateTime createdAt
) {
    public static AddressResponse from(Address a) {
        return new AddressResponse(
                a.getId(),
                a.getUser().getId(),
                a.getLabel(),
                a.getAddressText(),
                a.getLatitude(),
                a.getLongitude(),
                a.getIsDefault(),
                a.getCreatedAt()
        );
    }
}
