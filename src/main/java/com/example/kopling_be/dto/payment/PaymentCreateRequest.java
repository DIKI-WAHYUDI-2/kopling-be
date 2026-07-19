package com.example.kopling_be.dto.payment;

import com.example.kopling_be.entity.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * status sengaja tidak ada di sini, payment baru selalu mulai dari 'pending'
 * (sama seperti default kolomnya di DB). paidAt juga tidak ada, baru diisi
 * lewat update begitu pembayaran dikonfirmasi.
 */
public record PaymentCreateRequest(
        @NotNull UUID orderId,
        @NotNull PaymentMethod method,
        @Size(max = 100) String providerReference,
        @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal amount
) {
}
