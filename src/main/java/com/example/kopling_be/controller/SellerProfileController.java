package com.example.kopling_be.controller;

import com.example.kopling_be.dto.seller.SellerProfileCreateRequest;
import com.example.kopling_be.dto.seller.SellerProfileResponse;
import com.example.kopling_be.dto.seller.SellerProfileUpdateRequest;
import com.example.kopling_be.service.SellerProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/seller-profiles")
@RequiredArgsConstructor
public class SellerProfileController {

    private final SellerProfileService sellerProfileService;

    @PostMapping
    public ResponseEntity<SellerProfileResponse> create(
            @Valid @RequestBody SellerProfileCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sellerProfileService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SellerProfileResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(sellerProfileService.getById(id));
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<SellerProfileResponse> getByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(sellerProfileService.getByUserId(userId));
    }

    @GetMapping
    public ResponseEntity<Page<SellerProfileResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(sellerProfileService.getAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SellerProfileResponse> update(
            @PathVariable UUID id, @Valid @RequestBody SellerProfileUpdateRequest request) {
        return ResponseEntity.ok(sellerProfileService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        sellerProfileService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
