package com.example.kopling_be.dto.payment;

import com.example.kopling_be.entity.Payment;
import com.example.kopling_be.entity.enums.PaymentMethod;
import com.example.kopling_be.entity.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID orderId,
        String orderCode,
        PaymentMethod method,
        String providerReference,
        BigDecimal amount,
        PaymentStatus status,
        OffsetDateTime paidAt,
        OffsetDateTime createdAt
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getOrder().getId(),
                p.getOrder().getOrderCode(),
                p.getMethod(),
                p.getProviderReference(),
                p.getAmount(),
                p.getStatus(),
                p.getPaidAt(),
                p.getCreatedAt()
        );
    }
}
