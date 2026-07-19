package com.example.kopling_be.controller;

import com.example.kopling_be.dto.favorite.FavoriteCreateRequest;
import com.example.kopling_be.dto.favorite.FavoriteResponse;
import com.example.kopling_be.service.FavoriteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping
    public ResponseEntity<FavoriteResponse> create(@Valid @RequestBody FavoriteCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(favoriteService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FavoriteResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(favoriteService.getById(id));
    }

    /**
     * Filter opsional: pakai salah satu query param aja (buyerId atau sellerId).
     * Kalau nggak ada yang dikirim, balikin semua favorite (paged).
     */
    @GetMapping
    public ResponseEntity<Page<FavoriteResponse>> getAll(
            @RequestParam(required = false) UUID buyerId,
            @RequestParam(required = false) UUID sellerId,
            Pageable pageable) {
        if (buyerId != null) {
            return ResponseEntity.ok(favoriteService.getByBuyer(buyerId, pageable));
        }
        if (sellerId != null) {
            return ResponseEntity.ok(favoriteService.getBySeller(sellerId, pageable));
        }
        return ResponseEntity.ok(favoriteService.getAll(pageable));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        favoriteService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Unfavorite langsung pakai pasangan buyerId + sellerId, tanpa perlu tau id favorite-nya.
     */
    @DeleteMapping
    public ResponseEntity<Void> deleteByBuyerAndSeller(
            @RequestParam UUID buyerId,
            @RequestParam UUID sellerId) {
        favoriteService.deleteByBuyerAndSeller(buyerId, sellerId);
        return ResponseEntity.noContent().build();
    }
}
