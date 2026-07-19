package com.example.kopling_be.dto.order;

import com.example.kopling_be.entity.Order;
import com.example.kopling_be.entity.enums.OrderStatus;
import com.example.kopling_be.entity.enums.OrderType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String orderCode,
        UUID buyerId,
        String buyerName,
        UUID sellerId,
        String sellerStoreName,
        OrderStatus status,
        OrderType orderType,
        BigDecimal subtotal,
        BigDecimal serviceFee,
        BigDecimal total,
        String notes,
        UUID deliveryAddressId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static OrderResponse from(Order o) {
        return new OrderResponse(
                o.getId(), o.getOrderCode(),
                o.getBuyer().getId(), o.getBuyer().getName(),
                o.getSeller().getId(), o.getSeller().getStoreName(),
                o.getStatus(), o.getOrderType(),
                o.getSubtotal(), o.getServiceFee(), o.getTotal(),
                o.getNotes(), o.getDeliveryAddress() != null ? o.getDeliveryAddress().getId() : null,
                o.getCreatedAt(), o.getUpdatedAt()
        );
    }
}
