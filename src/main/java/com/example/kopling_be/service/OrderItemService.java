package com.example.kopling_be.service;

import com.example.kopling_be.dto.orderitem.OrderItemCreateRequest;
import com.example.kopling_be.dto.orderitem.OrderItemResponse;
import com.example.kopling_be.dto.orderitem.OrderItemUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderItemService {
    OrderItemResponse create(OrderItemCreateRequest request);
    OrderItemResponse getById(UUID id);
    Page<OrderItemResponse> getAll(Pageable pageable);
    Page<OrderItemResponse> getByOrder(UUID orderId, Pageable pageable);
    Page<OrderItemResponse> getByProduct(UUID productId, Pageable pageable);
    OrderItemResponse update(UUID id, OrderItemUpdateRequest request);
    void delete(UUID id);
}
