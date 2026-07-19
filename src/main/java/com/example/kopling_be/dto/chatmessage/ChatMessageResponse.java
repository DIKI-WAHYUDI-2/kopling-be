package com.example.kopling_be.dto.chatmessage;

import com.example.kopling_be.entity.ChatMessage;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ChatMessageResponse(
        UUID id,
        UUID roomId,
        UUID senderId,
        String senderName,
        String messageText,
        Boolean isRead,
        OffsetDateTime createdAt
) {
    public static ChatMessageResponse from(ChatMessage m) {
        return new ChatMessageResponse(
                m.getId(),
                m.getRoom().getId(),
                m.getSender().getId(), m.getSender().getName(),
                m.getMessageText(),
                m.getIsRead(),
                m.getCreatedAt()
        );
    }
}
