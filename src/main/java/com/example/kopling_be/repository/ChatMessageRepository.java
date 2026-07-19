package com.example.kopling_be.repository;

import com.example.kopling_be.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {
    Page<ChatMessage> findByRoomId(UUID roomId, Pageable pageable);
    Page<ChatMessage> findByRoomIdOrderByCreatedAtAsc(UUID roomId, Pageable pageable);
    long countByRoomIdAndIsReadFalse(UUID roomId);
}
