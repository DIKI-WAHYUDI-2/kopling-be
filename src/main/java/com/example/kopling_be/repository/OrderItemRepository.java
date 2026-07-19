package com.example.kopling_be.repository;

import com.example.kopling_be.entity.OrderItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {
    Page<OrderItem> findByOrderId(UUID orderId, Pageable pageable);
    List<OrderItem> findByOrderId(UUID orderId);
    Page<OrderItem> findByProductId(UUID productId, Pageable pageable);
}
