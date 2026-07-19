package com.example.kopling_be.controller;

import com.example.kopling_be.dto.sellerlocationhistory.SellerLocationHistoryCreateRequest;
import com.example.kopling_be.dto.sellerlocationhistory.SellerLocationHistoryResponse;
import com.example.kopling_be.dto.sellerlocationhistory.SellerLocationHistoryUpdateRequest;
import com.example.kopling_be.service.SellerLocationHistoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/seller-location-history")
@RequiredArgsConstructor
public class SellerLocationHistoryController {

    private final SellerLocationHistoryService sellerLocationHistoryService;

    @PostMapping
    public ResponseEntity<SellerLocationHistoryResponse> create(
            @Valid @RequestBody SellerLocationHistoryCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sellerLocationHistoryService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SellerLocationHistoryResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(sellerLocationHistoryService.getById(id));
    }

    /**
     * Titik lokasi paling baru yang tercatat buat satu seller.
     */
    @GetMapping("/latest")
    public ResponseEntity<SellerLocationHistoryResponse> getLatest(@RequestParam UUID sellerId) {
        return ResponseEntity.ok(sellerLocationHistoryService.getLatestBySeller(sellerId));
    }

    /**
     * Filter opsional lewat ?sellerId=. Kalau nggak dikirim, balikin semua (paged).
     */
    @GetMapping
    public ResponseEntity<Page<SellerLocationHistoryResponse>> getAll(
            @RequestParam(required = false) UUID sellerId,
            Pageable pageable) {
        if (sellerId != null) {
            return ResponseEntity.ok(sellerLocationHistoryService.getBySeller(sellerId, pageable));
        }
        return ResponseEntity.ok(sellerLocationHistoryService.getAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SellerLocationHistoryResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SellerLocationHistoryUpdateRequest request) {
        return ResponseEntity.ok(sellerLocationHistoryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        sellerLocationHistoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
