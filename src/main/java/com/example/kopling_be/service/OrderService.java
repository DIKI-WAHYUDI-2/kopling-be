package com.example.kopling_be.service;

import com.example.kopling_be.dto.order.OrderCreateRequest;
import com.example.kopling_be.dto.order.OrderResponse;
import com.example.kopling_be.dto.order.OrderUpdateRequest;
import com.example.kopling_be.entity.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderService {
    OrderResponse create(OrderCreateRequest request);
    OrderResponse getById(UUID id);
    Page<OrderResponse> getAll(Pageable pageable);
    Page<OrderResponse> getByBuyer(UUID buyerId, Pageable pageable);
    Page<OrderResponse> getBySeller(UUID sellerId, Pageable pageable);
    Page<OrderResponse> getByStatus(OrderStatus status, Pageable pageable);
    OrderResponse update(UUID id, OrderUpdateRequest request);
    void delete(UUID id);
}
