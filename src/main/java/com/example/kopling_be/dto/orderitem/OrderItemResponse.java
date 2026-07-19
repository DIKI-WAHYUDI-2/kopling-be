package com.example.kopling_be.dto.orderitem;

import com.example.kopling_be.entity.OrderItem;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID id,
        UUID orderId,
        UUID productId,
        String productNameSnapshot,
        BigDecimal priceSnapshot,
        Short quantity,
        BigDecimal subtotal
) {
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getOrder().getId(),
                item.getProduct() != null ? item.getProduct().getId() : null,
                item.getProductNameSnapshot(),
                item.getPriceSnapshot(),
                item.getQuantity(),
                item.getSubtotal()
        );
    }
}
