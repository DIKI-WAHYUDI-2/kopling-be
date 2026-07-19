package com.example.kopling_be.repository;

import com.example.kopling_be.entity.ChatRoom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, UUID> {
    Page<ChatRoom> findByBuyerId(UUID buyerId, Pageable pageable);
    Page<ChatRoom> findBySellerId(UUID sellerId, Pageable pageable);
    Page<ChatRoom> findByOrderId(UUID orderId, Pageable pageable);
    Optional<ChatRoom> findByBuyerIdAndSellerId(UUID buyerId, UUID sellerId);
    boolean existsByBuyerIdAndSellerId(UUID buyerId, UUID sellerId);
}
