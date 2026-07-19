package com.example.kopling_be.service.impl;

import com.example.kopling_be.dto.payment.PaymentCreateRequest;
import com.example.kopling_be.dto.payment.PaymentResponse;
import com.example.kopling_be.dto.payment.PaymentUpdateRequest;
import com.example.kopling_be.entity.Order;
import com.example.kopling_be.entity.Payment;
import com.example.kopling_be.entity.enums.PaymentStatus;
import com.example.kopling_be.exception.ResourceNotFoundException;
import com.example.kopling_be.repository.OrderRepository;
import com.example.kopling_be.repository.PaymentRepository;
import com.example.kopling_be.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Override
    public PaymentResponse create(PaymentCreateRequest request) {
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order tidak ditemukan: " + request.orderId()));

        Payment payment = Payment.builder()
                .order(order)
                .method(request.method())
                .providerReference(request.providerReference())
                .amount(request.amount())
                .status(PaymentStatus.pending)
                .build();

        return PaymentResponse.from(paymentRepository.save(payment));
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getById(UUID id) {
        return PaymentResponse.from(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponse> getAll(Pageable pageable) {
        return paymentRepository.findAll(pageable).map(PaymentResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponse> getByOrder(UUID orderId, Pageable pageable) {
        return paymentRepository.findByOrderId(orderId, pageable).map(PaymentResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getByOrder(UUID orderId) {
        return paymentRepository.findByOrderId(orderId).stream()
                .map(PaymentResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponse> getByStatus(PaymentStatus status, Pageable pageable) {
        return paymentRepository.findByStatus(status, pageable).map(PaymentResponse::from);
    }

    @Override
    public PaymentResponse update(UUID id, PaymentUpdateRequest request) {
        Payment payment = findEntity(id);

        if (request.method() != null) payment.setMethod(request.method());
        if (request.providerReference() != null) payment.setProviderReference(request.providerReference());
        if (request.amount() != null) payment.setAmount(request.amount());

        if (request.status() != null) {
            payment.setStatus(request.status());
            if (request.status() == PaymentStatus.paid && request.paidAt() == null && payment.getPaidAt() == null) {
                payment.setPaidAt(OffsetDateTime.now());
            }
        }
        if (request.paidAt() != null) payment.setPaidAt(request.paidAt());

        return PaymentResponse.from(paymentRepository.save(payment));
    }

    @Override
    public void delete(UUID id) {
        if (!paymentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Payment tidak ditemukan: " + id);
        }
        paymentRepository.deleteById(id);
    }

    private Payment findEntity(UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment tidak ditemukan: " + id));
    }
}
