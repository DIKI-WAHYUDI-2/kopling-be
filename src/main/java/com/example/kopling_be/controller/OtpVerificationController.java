package com.example.kopling_be.controller;

import com.example.kopling_be.dto.otp.OtpVerificationCreateRequest;
import com.example.kopling_be.dto.otp.OtpVerificationResponse;
import com.example.kopling_be.dto.otp.OtpVerificationUpdateRequest;
import com.example.kopling_be.service.OtpVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/otp-verifications")
@RequiredArgsConstructor
public class OtpVerificationController {

    private final OtpVerificationService otpVerificationService;

    @PostMapping
    public ResponseEntity<OtpVerificationResponse> create(@Valid @RequestBody OtpVerificationCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(otpVerificationService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OtpVerificationResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(otpVerificationService.getById(id));
    }

    /**
     * Ambil record OTP paling baru buat satu email (buat cek OTP aktif saat ini).
     */
    @GetMapping("/latest")
    public ResponseEntity<OtpVerificationResponse> getLatest(@RequestParam String email) {
        return ResponseEntity.ok(otpVerificationService.getLatestByEmail(email));
    }

    /**
     * Filter opsional lewat ?email=. Kalau nggak dikirim, balikin semua (paged).
     */
    @GetMapping
    public ResponseEntity<Page<OtpVerificationResponse>> getAll(
            @RequestParam(required = false) String email,
            Pageable pageable) {
        if (email != null) {
            return ResponseEntity.ok(otpVerificationService.getByEmail(email, pageable));
        }
        return ResponseEntity.ok(otpVerificationService.getAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OtpVerificationResponse> update(@PathVariable UUID id,
                                                           @Valid @RequestBody OtpVerificationUpdateRequest request) {
        return ResponseEntity.ok(otpVerificationService.update(id, request));
    }

    /**
     * Convenience: naikin attempt_count 1 setiap kali user salah masukin kode OTP.
     */
    @PostMapping("/{id}/increment-attempt")
    public ResponseEntity<OtpVerificationResponse> incrementAttempt(@PathVariable UUID id) {
        return ResponseEntity.ok(otpVerificationService.incrementAttempt(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        otpVerificationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
