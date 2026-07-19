package com.example.kopling_be.controller;

import com.example.kopling_be.dto.review.ReviewCreateRequest;
import com.example.kopling_be.dto.review.ReviewResponse;
import com.example.kopling_be.dto.review.ReviewUpdateRequest;
import com.example.kopling_be.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<ReviewResponse> create(@Valid @RequestBody ReviewCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(reviewService.getById(id));
    }

    /**
     * Lookup review spesifik lewat orderId (1 review per order).
     */
    @GetMapping("/by-order/{orderId}")
    public ResponseEntity<ReviewResponse> getByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(reviewService.getByOrder(orderId));
    }

    /**
     * Filter opsional: pakai salah satu query param aja (sellerId atau buyerId).
     * Kalau nggak ada yang dikirim, balikin semua review (paged).
     */
    @GetMapping
    public ResponseEntity<Page<ReviewResponse>> getAll(
            @RequestParam(required = false) UUID sellerId,
            @RequestParam(required = false) UUID buyerId,
            Pageable pageable) {
        if (sellerId != null) {
            return ResponseEntity.ok(reviewService.getBySeller(sellerId, pageable));
        }
        if (buyerId != null) {
            return ResponseEntity.ok(reviewService.getByBuyer(buyerId, pageable));
        }
        return ResponseEntity.ok(reviewService.getAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponse> update(@PathVariable UUID id,
                                                  @Valid @RequestBody ReviewUpdateRequest request) {
        return ResponseEntity.ok(reviewService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        reviewService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
