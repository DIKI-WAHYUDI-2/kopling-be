package com.example.kopling_be.dto.chatroom;

import java.util.UUID;

/**
 * Partial update: field yang null diabaikan (tidak diubah).
 * buyerId dan sellerId sengaja tidak bisa diubah lewat sini (unique pair sudah final
 * sejak room dibuat). Field ini dipakai buat nge-link room ke order setelah checkout.
 */
public record ChatRoomUpdateRequest(
        UUID orderId
) {
}
