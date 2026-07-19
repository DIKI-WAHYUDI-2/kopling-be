package com.example.kopling_be.service;

import com.example.kopling_be.dto.chatmessage.ChatMessageCreateRequest;
import com.example.kopling_be.dto.chatmessage.ChatMessageResponse;
import com.example.kopling_be.dto.chatmessage.ChatMessageUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ChatMessageService {
    ChatMessageResponse create(ChatMessageCreateRequest request);
    ChatMessageResponse getById(UUID id);
    Page<ChatMessageResponse> getAll(Pageable pageable);
    Page<ChatMessageResponse> getByRoom(UUID roomId, Pageable pageable);
    long countUnreadInRoom(UUID roomId);
    ChatMessageResponse update(UUID id, ChatMessageUpdateRequest request);
    void delete(UUID id);
}
