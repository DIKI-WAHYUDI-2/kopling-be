package com.example.kopling_be.service;

import com.example.kopling_be.dto.payment.PaymentCreateRequest;
import com.example.kopling_be.dto.payment.PaymentResponse;
import com.example.kopling_be.dto.payment.PaymentUpdateRequest;
import com.example.kopling_be.entity.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface PaymentService {
    PaymentResponse create(PaymentCreateRequest request);
    PaymentResponse getById(UUID id);
    Page<PaymentResponse> getAll(Pageable pageable);
    Page<PaymentResponse> getByOrder(UUID orderId, Pageable pageable);
    List<PaymentResponse> getByOrder(UUID orderId);
    Page<PaymentResponse> getByStatus(PaymentStatus status, Pageable pageable);
    PaymentResponse update(UUID id, PaymentUpdateRequest request);
    void delete(UUID id);
}
