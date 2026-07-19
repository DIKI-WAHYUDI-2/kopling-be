package com.example.kopling_be.controller;

import com.example.kopling_be.dto.address.AddressCreateRequest;
import com.example.kopling_be.dto.address.AddressResponse;
import com.example.kopling_be.dto.address.AddressUpdateRequest;
import com.example.kopling_be.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    public ResponseEntity<AddressResponse> create(@Valid @RequestBody AddressCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(addressService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AddressResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(addressService.getById(id));
    }

    /**
     * Filter opsional lewat ?userId=. Kalau nggak dikirim, balikin semua address (paged).
     */
    @GetMapping
    public ResponseEntity<Page<AddressResponse>> getAll(
            @RequestParam(required = false) UUID userId,
            Pageable pageable) {
        if (userId != null) {
            return ResponseEntity.ok(addressService.getByUser(userId, pageable));
        }
        return ResponseEntity.ok(addressService.getAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AddressResponse> update(@PathVariable UUID id,
                                                   @Valid @RequestBody AddressUpdateRequest request) {
        return ResponseEntity.ok(addressService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        addressService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
