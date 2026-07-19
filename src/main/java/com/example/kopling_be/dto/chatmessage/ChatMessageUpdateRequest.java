package com.example.kopling_be.dto.chatmessage;

/**
 * Partial update: field yang null diabaikan (tidak diubah).
 * Pesan chat by design immutable isinya (roomId, senderId, messageText tidak bisa
 * diubah lewat sini) — yang bisa diupdate cuma status baca (isRead).
 */
public record ChatMessageUpdateRequest(
        Boolean isRead
) {
}
