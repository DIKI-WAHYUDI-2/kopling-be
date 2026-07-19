package com.example.kopling_be.controller;

import com.example.kopling_be.dto.payment.PaymentCreateRequest;
import com.example.kopling_be.dto.payment.PaymentResponse;
import com.example.kopling_be.dto.payment.PaymentUpdateRequest;
import com.example.kopling_be.entity.enums.PaymentStatus;
import com.example.kopling_be.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody PaymentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(paymentService.getById(id));
    }

    /**
     * Filter opsional: pakai salah satu query param aja (orderId atau status).
     * Kalau nggak ada yang dikirim, balikin semua payment (paged).
     */
    @GetMapping
    public ResponseEntity<Page<PaymentResponse>> getAll(
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) PaymentStatus status,
            Pageable pageable) {
        if (orderId != null) {
            return ResponseEntity.ok(paymentService.getByOrder(orderId, pageable));
        }
        if (status != null) {
            return ResponseEntity.ok(paymentService.getByStatus(status, pageable));
        }
        return ResponseEntity.ok(paymentService.getAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentResponse> update(@PathVariable UUID id,
                                                   @Valid @RequestBody PaymentUpdateRequest request) {
        return ResponseEntity.ok(paymentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        paymentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
