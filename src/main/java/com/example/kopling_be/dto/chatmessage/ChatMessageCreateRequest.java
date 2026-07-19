package com.example.kopling_be.dto.chatmessage;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ChatMessageCreateRequest(
        @NotNull UUID roomId,
        @NotNull UUID senderId,
        @NotBlank String messageText
) {
}
