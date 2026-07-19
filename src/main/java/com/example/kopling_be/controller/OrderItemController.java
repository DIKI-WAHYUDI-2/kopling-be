package com.example.kopling_be.controller;

import com.example.kopling_be.dto.orderitem.OrderItemCreateRequest;
import com.example.kopling_be.dto.orderitem.OrderItemResponse;
import com.example.kopling_be.dto.orderitem.OrderItemUpdateRequest;
import com.example.kopling_be.service.OrderItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/order-items")
@RequiredArgsConstructor
public class OrderItemController {

    private final OrderItemService orderItemService;

    @PostMapping
    public ResponseEntity<OrderItemResponse> create(@Valid @RequestBody OrderItemCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderItemService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderItemResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(orderItemService.getById(id));
    }

    /**
     * Filter opsional: pakai salah satu query param aja (orderId atau productId).
     * Kalau nggak ada yang dikirim, balikin semua order item (paged).
     */
    @GetMapping
    public ResponseEntity<Page<OrderItemResponse>> getAll(
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) UUID productId,
            Pageable pageable) {
        if (orderId != null) {
            return ResponseEntity.ok(orderItemService.getByOrder(orderId, pageable));
        }
        if (productId != null) {
            return ResponseEntity.ok(orderItemService.getByProduct(productId, pageable));
        }
        return ResponseEntity.ok(orderItemService.getAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderItemResponse> update(@PathVariable UUID id,
                                                     @Valid @RequestBody OrderItemUpdateRequest request) {
        return ResponseEntity.ok(orderItemService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        orderItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
