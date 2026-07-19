package com.example.kopling_be.controller;

import com.example.kopling_be.dto.sellerlocation.SellerLocationCreateRequest;
import com.example.kopling_be.dto.sellerlocation.SellerExploreResponse;
import com.example.kopling_be.dto.sellerlocation.SellerLocationResponse;
import com.example.kopling_be.dto.sellerlocation.SellerLocationUpdateRequest;
import com.example.kopling_be.service.SellerLocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/seller-locations")
@RequiredArgsConstructor
public class SellerLocationController {

    private final SellerLocationService sellerLocationService;

    @PostMapping
    public ResponseEntity<SellerLocationResponse> create(@Valid @RequestBody SellerLocationCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sellerLocationService.create(request));
    }

    /**
     * Path pakai sellerId (bukan "id" generik), karena seller_id itu sendiri PK-nya.
     */
    @GetMapping("/{sellerId}")
    public ResponseEntity<SellerLocationResponse> getBySellerId(@PathVariable UUID sellerId) {
        return ResponseEntity.ok(sellerLocationService.getBySellerId(sellerId));
    }

    @GetMapping
    public ResponseEntity<Page<SellerLocationResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(sellerLocationService.getAll(pageable));
    }

    /**
     * Endpoint khusus halaman Explore FE: gabungan lokasi + profil toko +
     * harga termurah produk aktif, satu response per seller.
     */
    @GetMapping("/explore")
    public ResponseEntity<Page<SellerExploreResponse>> getAllForExplore(Pageable pageable) {
        return ResponseEntity.ok(sellerLocationService.getAllForExplore(pageable));
    }

    @PutMapping("/{sellerId}")
    public ResponseEntity<SellerLocationResponse> update(
            @PathVariable UUID sellerId,
            @Valid @RequestBody SellerLocationUpdateRequest request) {
        return ResponseEntity.ok(sellerLocationService.update(sellerId, request));
    }

    @DeleteMapping("/{sellerId}")
    public ResponseEntity<Void> delete(@PathVariable UUID sellerId) {
        sellerLocationService.delete(sellerId);
        return ResponseEntity.noContent().build();
    }
}
