package com.example.kopling_be.dto.payment;

import com.example.kopling_be.entity.enums.PaymentMethod;
import com.example.kopling_be.entity.enums.PaymentStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Partial update: field yang null diabaikan (tidak diubah).
 * orderId sengaja tidak bisa diubah lewat sini (payment selalu ikut order awal).
 * Kalau status diubah jadi 'paid' dan paidAt tidak dikirim eksplisit, paidAt
 * otomatis diisi now() di service layer.
 */
public record PaymentUpdateRequest(
        PaymentMethod method,
        @Size(max = 100) String providerReference,
        @DecimalMin(value = "0.0", inclusive = true) BigDecimal amount,
        PaymentStatus status,
        OffsetDateTime paidAt
) {
}
