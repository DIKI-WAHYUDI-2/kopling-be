package com.example.kopling_be.dto.chatroom;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ChatRoomCreateRequest(
        @NotNull UUID buyerId,
        @NotNull UUID sellerId,
        UUID orderId
) {
}
