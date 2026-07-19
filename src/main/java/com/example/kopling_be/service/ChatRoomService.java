package com.example.kopling_be.service;

import com.example.kopling_be.dto.chatroom.ChatRoomCreateRequest;
import com.example.kopling_be.dto.chatroom.ChatRoomResponse;
import com.example.kopling_be.dto.chatroom.ChatRoomUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ChatRoomService {
    ChatRoomResponse create(ChatRoomCreateRequest request);
    ChatRoomResponse getById(UUID id);
    Page<ChatRoomResponse> getAll(Pageable pageable);
    Page<ChatRoomResponse> getByBuyer(UUID buyerId, Pageable pageable);
    Page<ChatRoomResponse> getBySeller(UUID sellerId, Pageable pageable);
    Page<ChatRoomResponse> getByOrder(UUID orderId, Pageable pageable);
    ChatRoomResponse getByBuyerAndSeller(UUID buyerId, UUID sellerId);
    ChatRoomResponse update(UUID id, ChatRoomUpdateRequest request);
    void delete(UUID id);
}
