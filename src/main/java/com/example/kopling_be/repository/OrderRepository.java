package com.example.kopling_be.repository;

import com.example.kopling_be.entity.Order;
import com.example.kopling_be.entity.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    boolean existsByOrderCode(String orderCode);
    Page<Order> findByBuyerId(UUID buyerId, Pageable pageable);
    Page<Order> findBySellerId(UUID sellerId, Pageable pageable);
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
}
