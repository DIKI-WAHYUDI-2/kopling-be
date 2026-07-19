package com.example.kopling_be.repository;

import com.example.kopling_be.entity.Payment;
import com.example.kopling_be.entity.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Page<Payment> findByOrderId(UUID orderId, Pageable pageable);
    List<Payment> findByOrderId(UUID orderId);
    Page<Payment> findByStatus(PaymentStatus status, Pageable pageable);
    Optional<Payment> findTopByOrderIdOrderByCreatedAtDesc(UUID orderId);
}
