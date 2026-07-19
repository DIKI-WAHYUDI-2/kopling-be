package com.example.kopling_be.controller;

import com.example.kopling_be.dto.order.OrderCreateRequest;
import com.example.kopling_be.dto.order.OrderResponse;
import com.example.kopling_be.dto.order.OrderUpdateRequest;
import com.example.kopling_be.entity.enums.OrderStatus;
import com.example.kopling_be.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    /**
     * Filter opsional: pakai salah satu query param aja (buyerId, sellerId, atau status).
     * Kalau nggak ada yang dikirim, balikin semua order (paged).
     */
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAll(
            @RequestParam(required = false) UUID buyerId,
            @RequestParam(required = false) UUID sellerId,
            @RequestParam(required = false) OrderStatus status,
            Pageable pageable) {
        if (buyerId != null) {
            return ResponseEntity.ok(orderService.getByBuyer(buyerId, pageable));
        }
        if (sellerId != null) {
            return ResponseEntity.ok(orderService.getBySeller(sellerId, pageable));
        }
        if (status != null) {
            return ResponseEntity.ok(orderService.getByStatus(status, pageable));
        }
        return ResponseEntity.ok(orderService.getAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderResponse> update(@PathVariable UUID id,
                                                 @Valid @RequestBody OrderUpdateRequest request) {
        return ResponseEntity.ok(orderService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
