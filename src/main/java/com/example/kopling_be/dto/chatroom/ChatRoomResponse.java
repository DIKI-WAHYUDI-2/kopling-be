package com.example.kopling_be.dto.chatroom;

import com.example.kopling_be.entity.ChatRoom;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ChatRoomResponse(
        UUID id,
        UUID buyerId,
        String buyerName,
        UUID sellerId,
        String sellerStoreName,
        UUID orderId,
        String orderCode,
        OffsetDateTime createdAt
) {
    public static ChatRoomResponse from(ChatRoom r) {
        return new ChatRoomResponse(
                r.getId(),
                r.getBuyer().getId(), r.getBuyer().getName(),
                r.getSeller().getId(), r.getSeller().getStoreName(),
                r.getOrder() != null ? r.getOrder().getId() : null,
                r.getOrder() != null ? r.getOrder().getOrderCode() : null,
                r.getCreatedAt()
        );
    }
}
